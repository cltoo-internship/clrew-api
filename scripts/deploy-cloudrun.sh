#!/usr/bin/env bash
# clrew-api 의 GCP 인프라를 만들고(이미 있으면 건너뛴다) Cloud Run 서비스 설정 전체를 반영한다.
#   - 평소 배포는 GitHub Actions(.github/workflows/deploy.yml)가 main 머지마다 "이미지만" 바꿔서 한다.
#   - 이 스크립트는 처음 세팅할 때, 그리고 환경변수·시크릿·CORS·인스턴스 수 같은 서비스 설정을 바꿀 때 돌린다.
#     --env-vars-file / --set-secrets 가 기존 값을 전부 덮어쓰므로 Cloud Run 설정은 콘솔에서 직접 고치지 말고 여기서 바꾼다.
#
# 구성
#   - API: Cloud Run (서비스 계정 clrew-api-sa)
#   - DB: Cloud SQL (PostgreSQL 16, public IP). 앱은 Cloud SQL Java 커넥터(DB_URL 의 socketFactory)로 붙는다.
#     커넥터가 IAM(roles/cloudsql.client) 인증 + 자체 암호화 터널을 쓰므로 허용 IP(authorized networks)는 열지 않는다.
#   - 미디어: GCS 버킷을 S3 호환 API(https://storage.googleapis.com)로 쓴다. 인증은 API 서비스 계정의 HMAC 키.
#   - 비밀값(DB 비밀번호, JWT secret, HMAC access id/secret, 관리자 비밀번호)은 Secret Manager 에 처음 한 번 생성한다.
#   - 관리자: 앱 기동 시 AdminMemberSeedConfig 가 ADMIN_EMAIL 계정을 만들거나(없으면) role 을 ADMIN 으로 올린다(이미 가입했으면).
#   - CD 인증: GitHub Actions 가 키 파일 없이 배포 전용 서비스 계정(github-deployer)을 쓰도록 Workload Identity Federation 을 만든다.
#
# 사용: ./scripts/deploy-cloudrun.sh
#   FRONTEND_ORIGINS=a,b   프론트 origin (콤마 구분, 끝의 / 는 떼어 낸다)
#   ADMIN_PASSWORD=...     처음 배포 시 관리자 비밀번호 (없으면 랜덤 생성)
#   SKIP_BUILD=1           이미지를 새로 빌드하지 않고 지금 배포된 이미지 그대로 설정만 반영한다
set -euo pipefail

PROJECT_ID="${PROJECT_ID:-clrunners-api}"
FRONTEND_ORIGINS="${FRONTEND_ORIGINS:-https://clrunners.vercel.app}"

REGION="${REGION:-asia-northeast3}"
AR_REPO="${AR_REPO:-clrew}"
API_SERVICE="${API_SERVICE:-clrew-api}"
API_SA_NAME="${API_SA_NAME:-clrew-api-sa}"
SQL_INSTANCE="${SQL_INSTANCE:-clrew-db}"
SQL_TIER="${SQL_TIER:-db-f1-micro}"
DB_NAME="${DB_NAME:-clrew}"
DB_USER="${DB_USER:-clrew}"
MEDIA_BUCKET="${MEDIA_BUCKET:-${PROJECT_ID}-clrew-media}"
DB_PASSWORD_SECRET="${DB_PASSWORD_SECRET:-clrew-db-password}"
JWT_SECRET_SECRET="${JWT_SECRET_SECRET:-clrew-jwt-secret}"
HMAC_ACCESS_ID_SECRET="${HMAC_ACCESS_ID_SECRET:-clrew-hmac-access-id}"
HMAC_SECRET_SECRET="${HMAC_SECRET_SECRET:-clrew-hmac-secret}"
ADMIN_EMAIL="${ADMIN_EMAIL:-admin@cltoo.com}"
ADMIN_NAME="${ADMIN_NAME:-관리자}"
ADMIN_PASSWORD_SECRET="${ADMIN_PASSWORD_SECRET:-clrew-admin-password}"
SPRING_PROFILE="${SPRING_PROFILE:-prod}"
# db-f1-micro 는 동시 커넥션이 25개 안팎이다. 인스턴스마다 Hikari 기본 풀 10개를 잡으므로 2대(20개)를 넘기지 않는다.
MAX_INSTANCES="${MAX_INSTANCES:-2}"
# GitHub Actions 배포 인증. 이름을 바꾸면 .github/workflows/deploy.yml 의 WIF_PROVIDER / DEPLOYER_SA 도 같이 바꾼다.
GITHUB_REPO="${GITHUB_REPO:-cltoo-internship/clrew-api}"
WIF_POOL="${WIF_POOL:-github}"
WIF_PROVIDER="${WIF_PROVIDER:-clrew-api}"
DEPLOYER_SA_NAME="${DEPLOYER_SA_NAME:-github-deployer}"

ROOT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
if [[ -z "${IMAGE_TAG:-}" ]]; then
  IMAGE_TAG="$(git -C "$ROOT_DIR" rev-parse --short HEAD 2>/dev/null || date +%Y%m%d%H%M%S)"
  # 이미지에 들어가는 파일에 커밋 안 된 변경이 있으면 커밋 SHA 와 구분되게 태그를 붙인다 (CD 는 커밋 SHA 그대로 쓴다).
  if [[ -n "$(git -C "$ROOT_DIR" status --porcelain -- src gradle build.gradle.kts settings.gradle.kts gradle.properties Dockerfile 2>/dev/null)" ]]; then
    IMAGE_TAG="${IMAGE_TAG}-dirty-$(date +%H%M%S)"
  fi
fi

# 사용자의 gcloud 기본 프로젝트(gcloud config)를 바꾸지 않고 이 스크립트 안에서만 프로젝트를 고정한다.
export CLOUDSDK_CORE_PROJECT="$PROJECT_ID"

API_SA="${API_SA_NAME}@${PROJECT_ID}.iam.gserviceaccount.com"
DEPLOYER_SA="${DEPLOYER_SA_NAME}@${PROJECT_ID}.iam.gserviceaccount.com"
API_IMAGE="${REGION}-docker.pkg.dev/${PROJECT_ID}/${AR_REPO}/${API_SERVICE}:${IMAGE_TAG}"
# 브라우저 Origin 헤더에는 끝 / 가 없어서, 붙어 있으면 CORS 비교가 어긋난다.
FRONTEND_ORIGINS="$(printf '%s' "$FRONTEND_ORIGINS" | sed -E 's#/+(,|$)#\1#g')"

log() { printf '\n==> %s\n' "$*"; }

secret_exists() { gcloud secrets describe "$1" >/dev/null 2>&1; }

# 시크릿이 없으면 만들고, 값은 새 버전으로 추가한다.
put_secret() {
  secret_exists "$1" || gcloud secrets create "$1" --replication-policy=automatic
  printf '%s' "$2" | gcloud secrets versions add "$1" --data-file=-
}

# 서비스 계정을 만든 직후에는 IAM 에 바로 보이지 않아 바인딩이 "does not exist" 로 실패할 수 있어 잠깐 기다린다.
ensure_service_account() {
  if ! gcloud iam service-accounts describe "$1@${PROJECT_ID}.iam.gserviceaccount.com" >/dev/null 2>&1; then
    gcloud iam service-accounts create "$1" --display-name="$2"
    sleep 10
  fi
}

log "API 활성화"
gcloud services enable \
  run.googleapis.com \
  cloudbuild.googleapis.com \
  artifactregistry.googleapis.com \
  sqladmin.googleapis.com \
  secretmanager.googleapis.com \
  storage.googleapis.com \
  iam.googleapis.com \
  iamcredentials.googleapis.com \
  sts.googleapis.com \
  cloudresourcemanager.googleapis.com

PROJECT_NUMBER="$(gcloud projects describe "$PROJECT_ID" --format='value(projectNumber)')"

log "Artifact Registry"
if ! gcloud artifacts repositories describe "$AR_REPO" --location="$REGION" >/dev/null 2>&1; then
  gcloud artifacts repositories create "$AR_REPO" --repository-format=docker --location="$REGION"
fi

log "API 서비스 계정"
ensure_service_account "$API_SA_NAME" "clrew-api (Cloud Run)"
gcloud projects add-iam-policy-binding "$PROJECT_ID" \
  --member="serviceAccount:${API_SA}" --role=roles/cloudsql.client --condition=None >/dev/null

log "Secret Manager (DB 비밀번호, JWT secret, 관리자 비밀번호)"
secret_exists "$DB_PASSWORD_SECRET" || put_secret "$DB_PASSWORD_SECRET" "$(openssl rand -base64 24 | tr -d '/+=')"
secret_exists "$JWT_SECRET_SECRET" || put_secret "$JWT_SECRET_SECRET" "$(openssl rand -base64 32)"
secret_exists "$ADMIN_PASSWORD_SECRET" || put_secret "$ADMIN_PASSWORD_SECRET" "${ADMIN_PASSWORD:-$(openssl rand -base64 18 | tr -d '/+=')}"

log "Cloud SQL (최초 생성은 수 분 걸린다)"
if ! gcloud sql instances describe "$SQL_INSTANCE" >/dev/null 2>&1; then
  gcloud sql instances create "$SQL_INSTANCE" \
    --database-version=POSTGRES_16 \
    --edition=enterprise \
    --tier="$SQL_TIER" \
    --region="$REGION" \
    --storage-size=10 \
    --database-flags=timezone=Asia/Seoul
fi
# DB 유저 비밀번호를 Secret Manager 값에 맞춘다 (없으면 만든다).
# 목록을 변수로 받은 뒤 검사한다: pipefail 상태에서 `gcloud ... | grep -q` 는 grep 이 먼저 끝나면 파이프 전체가 실패로 잡힐 수 있다.
DB_PASSWORD="$(gcloud secrets versions access latest --secret="$DB_PASSWORD_SECRET")"
SQL_USERS="$(gcloud sql users list --instance="$SQL_INSTANCE" --format='value(name)')"
if grep -qx "$DB_USER" <<<"$SQL_USERS"; then
  gcloud sql users set-password "$DB_USER" --instance="$SQL_INSTANCE" --password="$DB_PASSWORD"
else
  gcloud sql users create "$DB_USER" --instance="$SQL_INSTANCE" --password="$DB_PASSWORD"
fi
unset DB_PASSWORD
if ! gcloud sql databases describe "$DB_NAME" --instance="$SQL_INSTANCE" >/dev/null 2>&1; then
  gcloud sql databases create "$DB_NAME" --instance="$SQL_INSTANCE"
fi
SQL_CONNECTION_NAME="$(gcloud sql instances describe "$SQL_INSTANCE" --format='value(connectionName)')"

log "미디어 버킷 (GCS)"
if ! gcloud storage buckets describe "gs://${MEDIA_BUCKET}" >/dev/null 2>&1; then
  gcloud storage buckets create "gs://${MEDIA_BUCKET}" \
    --location="$REGION" --uniform-bucket-level-access --public-access-prevention
fi
gcloud storage buckets add-iam-policy-binding "gs://${MEDIA_BUCKET}" \
  --member="serviceAccount:${API_SA}" --role=roles/storage.objectUser >/dev/null

# 인증카드 이미지 저장은 브라우저가 presigned URL 사진을 fetch 로 읽으므로 프론트 origin 에 GET CORS 를 연다.
CORS_FILE="$(mktemp)"
API_ENV_FILE="$(mktemp)"
trap 'rm -f "$CORS_FILE" "$API_ENV_FILE"' EXIT
CORS_ORIGINS_JSON="\"$(printf '%s' "$FRONTEND_ORIGINS" | sed 's/,/", "/g')\""
cat >"$CORS_FILE" <<EOF
[{"origin": [${CORS_ORIGINS_JSON}], "method": ["GET"], "responseHeader": ["*"], "maxAgeSeconds": 3600}]
EOF
gcloud storage buckets update "gs://${MEDIA_BUCKET}" --cors-file="$CORS_FILE"

log "HMAC 키 (S3 호환 API 인증)"
# HMAC secret 은 생성 시 한 번만 조회되므로 바로 Secret Manager 에 넣는다.
# 둘 중 하나라도 없으면 짝이 맞는 값을 알 수 없으니 새 키를 발급해 둘 다 새 버전으로 넣는다 (이전 키는 끝에 정리 안내).
if ! secret_exists "$HMAC_ACCESS_ID_SECRET" || ! secret_exists "$HMAC_SECRET_SECRET"; then
  HMAC_JSON="$(gcloud storage hmac create "$API_SA" --format=json)"
  put_secret "$HMAC_ACCESS_ID_SECRET" "$(jq -r '.metadata.accessId' <<<"$HMAC_JSON")"
  put_secret "$HMAC_SECRET_SECRET" "$(jq -r '.secret' <<<"$HMAC_JSON")"
  unset HMAC_JSON
fi

for secret in "$DB_PASSWORD_SECRET" "$JWT_SECRET_SECRET" "$HMAC_ACCESS_ID_SECRET" "$HMAC_SECRET_SECRET" "$ADMIN_PASSWORD_SECRET"; do
  gcloud secrets add-iam-policy-binding "$secret" \
    --member="serviceAccount:${API_SA}" --role=roles/secretmanager.secretAccessor >/dev/null
done

log "GitHub Actions 배포 인증 (Workload Identity Federation)"
ensure_service_account "$DEPLOYER_SA_NAME" "GitHub Actions deployer"

# 풀/프로바이더는 지워도 30일간 soft delete(DELETED) 상태로 남아 같은 ID 로 새로 만들 수 없으므로 그 상태면 복구한다.
pool_state="$(gcloud iam workload-identity-pools describe "$WIF_POOL" --location=global --format='value(state)' 2>/dev/null || true)"
case "$pool_state" in
  "") gcloud iam workload-identity-pools create "$WIF_POOL" --location=global --display-name="GitHub Actions" ;;
  DELETED) gcloud iam workload-identity-pools undelete "$WIF_POOL" --location=global ;;
esac

# main 브랜치에서 돈 이 저장소의 워크플로만 토큰을 교환할 수 있다 (workflow_run 트리거도 ref 는 main 이다).
WIF_PROVIDER_FLAGS=(
  --location=global
  --workload-identity-pool="$WIF_POOL"
  --issuer-uri="https://token.actions.githubusercontent.com"
  --attribute-mapping="google.subject=assertion.sub,attribute.repository=assertion.repository,attribute.ref=assertion.ref"
  --attribute-condition="assertion.repository == '${GITHUB_REPO}' && assertion.ref == 'refs/heads/main'"
)
provider_state="$(gcloud iam workload-identity-pools providers describe "$WIF_PROVIDER" \
  --workload-identity-pool="$WIF_POOL" --location=global --format='value(state)' 2>/dev/null || true)"
case "$provider_state" in
  "") gcloud iam workload-identity-pools providers create-oidc "$WIF_PROVIDER" "${WIF_PROVIDER_FLAGS[@]}" ;;
  DELETED)
    gcloud iam workload-identity-pools providers undelete "$WIF_PROVIDER" --workload-identity-pool="$WIF_POOL" --location=global
    gcloud iam workload-identity-pools providers update-oidc "$WIF_PROVIDER" "${WIF_PROVIDER_FLAGS[@]}" ;;
  *) gcloud iam workload-identity-pools providers update-oidc "$WIF_PROVIDER" "${WIF_PROVIDER_FLAGS[@]}" ;;
esac

# 배포 SA 권한은 "이미지 push + 새 리비전 배포"까지만 준다. 인프라 생성/IAM 변경은 이 스크립트를 사람이 돌려서 한다.
gcloud iam service-accounts add-iam-policy-binding "$DEPLOYER_SA" \
  --role=roles/iam.workloadIdentityUser \
  --member="principalSet://iam.googleapis.com/projects/${PROJECT_NUMBER}/locations/global/workloadIdentityPools/${WIF_POOL}/attribute.repository/${GITHUB_REPO}" >/dev/null
gcloud projects add-iam-policy-binding "$PROJECT_ID" \
  --member="serviceAccount:${DEPLOYER_SA}" --role=roles/run.developer --condition=None >/dev/null
gcloud artifacts repositories add-iam-policy-binding "$AR_REPO" --location="$REGION" \
  --member="serviceAccount:${DEPLOYER_SA}" --role=roles/artifactregistry.writer >/dev/null
# Cloud Run 리비전이 clrew-api-sa 로 돌게 하려면 배포하는 쪽이 그 SA 를 쓸(actAs) 권한이 있어야 한다.
gcloud iam service-accounts add-iam-policy-binding "$API_SA" \
  --member="serviceAccount:${DEPLOYER_SA}" --role=roles/iam.serviceAccountUser >/dev/null

if [[ -n "${SKIP_BUILD:-}" ]]; then
  log "이미지 빌드 건너뜀 (지금 배포된 이미지 사용)"
  API_IMAGE="$(gcloud run services describe "$API_SERVICE" --region="$REGION" \
    --format='value(spec.template.spec.containers[0].image)' 2>/dev/null || true)"
  : "${API_IMAGE:?SKIP_BUILD=1 은 이미 배포된 서비스가 있을 때만 쓸 수 있습니다}"
else
  log "이미지 빌드 (Cloud Build)"
  gcloud builds submit "$ROOT_DIR" --tag="$API_IMAGE"
fi

log "API 배포"
# app.media.s3.* / app.admin-seed.* 는 base 프로파일에 placeholder 가 없어 relaxed binding 이름(APP_MEDIA_S3_*, APP_ADMINSEED_*)으로 넘긴다.
# TZ: LocalDateTime.now() 가 JVM 기본 시간대를 쓰는데 Cloud Run 컨테이너 기본값은 UTC 다.
# S3 체크섬(WHEN_REQUIRED)은 S3Config 가 endpoint 가 있을 때 코드에서 설정하므로 환경변수로 넘기지 않는다.
cat >"$API_ENV_FILE" <<EOF
SPRING_PROFILES_ACTIVE: "${SPRING_PROFILE}"
TZ: "Asia/Seoul"
DB_URL: "jdbc:postgresql:///${DB_NAME}?cloudSqlInstance=${SQL_CONNECTION_NAME}&socketFactory=com.google.cloud.sql.postgres.SocketFactory"
DB_USERNAME: "${DB_USER}"
CORS_ALLOWED_ORIGINS: "${FRONTEND_ORIGINS}"
MEDIA_S3_BUCKET: "${MEDIA_BUCKET}"
MEDIA_S3_REGION: auto
APP_MEDIA_S3_ENDPOINT: https://storage.googleapis.com
APP_ADMINSEED_EMAIL: "${ADMIN_EMAIL}"
APP_ADMINSEED_NAME: "${ADMIN_NAME}"
EOF

gcloud run deploy "$API_SERVICE" \
  --image="$API_IMAGE" \
  --region="$REGION" \
  --service-account="$API_SA" \
  --port=8080 \
  --cpu=1 \
  --memory=1Gi \
  --cpu-boost \
  --min-instances=1 \
  --max-instances="$MAX_INSTANCES" \
  --env-vars-file="$API_ENV_FILE" \
  --set-secrets="DB_PASSWORD=${DB_PASSWORD_SECRET}:latest,JWT_SECRET=${JWT_SECRET_SECRET}:latest,APP_MEDIA_S3_ACCESSKEY=${HMAC_ACCESS_ID_SECRET}:latest,APP_MEDIA_S3_SECRETKEY=${HMAC_SECRET_SECRET}:latest,APP_ADMINSEED_PASSWORD=${ADMIN_PASSWORD_SECRET}:latest" \
  --allow-unauthenticated

log "완료"
echo "서비스 URL: $(gcloud run services describe "$API_SERVICE" --region="$REGION" --format='value(status.url)')"
echo "이미지: ${API_IMAGE}"
echo "GitHub Actions 설정값 (.github/workflows/deploy.yml 의 env 와 같아야 한다)"
echo "  WIF_PROVIDER: projects/${PROJECT_NUMBER}/locations/global/workloadIdentityPools/${WIF_POOL}/providers/${WIF_PROVIDER}"
echo "  DEPLOYER_SA:  ${DEPLOYER_SA}"
echo "관리자: ${ADMIN_EMAIL} (비밀번호: gcloud secrets versions access latest --secret=${ADMIN_PASSWORD_SECRET} --project=${PROJECT_ID})"

CURRENT_ACCESS_ID="$(gcloud secrets versions access latest --secret="$HMAC_ACCESS_ID_SECRET")"
UNUSED_HMAC_KEYS="$(gcloud storage hmac list --service-account="$API_SA" --format='value(accessId)' | grep -vx "$CURRENT_ACCESS_ID" || true)"
if [[ -n "$UNUSED_HMAC_KEYS" ]]; then
  echo "지금 쓰지 않는 HMAC 키 (미디어 업로드 확인 후 비활성화 → 삭제):"
  while read -r access_id; do
    echo "  gcloud storage hmac update ${access_id} --deactivate --project=${PROJECT_ID} && gcloud storage hmac delete ${access_id} --project=${PROJECT_ID}"
  done <<<"$UNUSED_HMAC_KEYS"
fi
