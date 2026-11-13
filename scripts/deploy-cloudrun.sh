#!/usr/bin/env bash
# clrew-api 를 GCP 에 배포한다. 여러 번 돌려도 이미 있는 리소스는 건너뛰고 이미지/서비스만 갱신한다.
#   - API: Cloud Run
#   - DB: Cloud SQL (PostgreSQL 16), private IP 만 둔다. Cloud Run 은 Direct VPC egress 로 같은 VPC 에 붙어 일반 JDBC 로 접속한다.
#   - 미디어: GCS 버킷을 S3 호환 API(https://storage.googleapis.com)로 쓴다. 인증은 API 서비스 계정의 HMAC 키.
#   - 비밀값(DB 비밀번호, JWT secret, HMAC 키, 관리자 비밀번호)은 Secret Manager 에 처음 한 번 생성한다.
#   - 관리자: 앱 기동 시 AdminMemberSeedConfig 가 ADMIN_EMAIL 계정을 만들거나(없으면) role 을 ADMIN 으로 올린다(이미 가입했으면).
#
# 사용: ./scripts/deploy-cloudrun.sh  (프론트 origin 추가 시 FRONTEND_ORIGINS=a,b 콤마 구분)
# 처음 배포 시 관리자 비밀번호를 정하려면 ADMIN_PASSWORD=... 를 같이 넘긴다. 없으면 랜덤 생성한다.
set -euo pipefail

PROJECT_ID="${PROJECT_ID:-clrunners}"
FRONTEND_ORIGINS="${FRONTEND_ORIGINS:-https://clrunners.vercel.app}"

REGION="${REGION:-asia-northeast3}"
AR_REPO="${AR_REPO:-clrew}"
API_SERVICE="${API_SERVICE:-clrew-api}"
SQL_INSTANCE="${SQL_INSTANCE:-clrew-db}"
SQL_TIER="${SQL_TIER:-db-f1-micro}"
VPC_NETWORK="${VPC_NETWORK:-default}"
VPC_SUBNET="${VPC_SUBNET:-default}"
PSA_RANGE="${PSA_RANGE:-google-managed-services-${VPC_NETWORK}}"
DB_NAME="${DB_NAME:-clrew}"
DB_USER="${DB_USER:-postgres}"
MEDIA_BUCKET="${MEDIA_BUCKET:-${PROJECT_ID}-clrew-media}"
DB_PASSWORD_SECRET="${DB_PASSWORD_SECRET:-clrew-db-password}"
JWT_SECRET_SECRET="${JWT_SECRET_SECRET:-clrew-jwt-secret}"
HMAC_ACCESS_ID_SECRET="${HMAC_ACCESS_ID_SECRET:-clrew-media-hmac-access-id}"
HMAC_SECRET_SECRET="${HMAC_SECRET_SECRET:-clrew-media-hmac-secret}"
ADMIN_EMAIL="${ADMIN_EMAIL:-admin@cltoo.com}"
ADMIN_NAME="${ADMIN_NAME:-관리자}"
ADMIN_PASSWORD_SECRET="${ADMIN_PASSWORD_SECRET:-clrew-admin-password}"
SPRING_PROFILE="${SPRING_PROFILE:-prod}"
ROOT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
IMAGE_TAG="${IMAGE_TAG:-$(git -C "$ROOT_DIR" rev-parse --short HEAD 2>/dev/null || date +%Y%m%d%H%M%S)}"

API_SA="${API_SERVICE}@${PROJECT_ID}.iam.gserviceaccount.com"
API_IMAGE="${REGION}-docker.pkg.dev/${PROJECT_ID}/${AR_REPO}/${API_SERVICE}:${IMAGE_TAG}"

log() { printf '\n==> %s\n' "$*"; }

secret_exists() { gcloud secrets describe "$1" >/dev/null 2>&1; }

create_secret() {
  gcloud secrets create "$1" --replication-policy=automatic
  printf '%s' "$2" | gcloud secrets versions add "$1" --data-file=-
}

gcloud config set project "$PROJECT_ID" >/dev/null

log "API 활성화"
gcloud services enable \
  run.googleapis.com \
  cloudbuild.googleapis.com \
  artifactregistry.googleapis.com \
  sqladmin.googleapis.com \
  servicenetworking.googleapis.com \
  compute.googleapis.com \
  secretmanager.googleapis.com \
  storage.googleapis.com

log "Artifact Registry"
if ! gcloud artifacts repositories describe "$AR_REPO" --location="$REGION" >/dev/null 2>&1; then
  gcloud artifacts repositories create "$AR_REPO" --repository-format=docker --location="$REGION"
fi

log "서비스 계정"
if ! gcloud iam service-accounts describe "$API_SA" >/dev/null 2>&1; then
  gcloud iam service-accounts create "$API_SERVICE" --display-name="$API_SERVICE"
fi

log "Secret Manager (DB 비밀번호, JWT secret, 관리자 비밀번호)"
secret_exists "$DB_PASSWORD_SECRET" || create_secret "$DB_PASSWORD_SECRET" "$(openssl rand -base64 24 | tr -d '/+=')"
secret_exists "$JWT_SECRET_SECRET" || create_secret "$JWT_SECRET_SECRET" "$(openssl rand -base64 32)"
secret_exists "$ADMIN_PASSWORD_SECRET" || create_secret "$ADMIN_PASSWORD_SECRET" "${ADMIN_PASSWORD:-$(openssl rand -base64 18 | tr -d '/+=')}"

log "Private Service Access (Cloud SQL private IP 용 VPC 피어링)"
if ! gcloud compute addresses describe "$PSA_RANGE" --global >/dev/null 2>&1; then
  gcloud compute addresses create "$PSA_RANGE" \
    --global --purpose=VPC_PEERING --prefix-length=16 --network="$VPC_NETWORK"
fi
if ! gcloud services vpc-peerings list --network="$VPC_NETWORK" --format='value(service)' | grep -q servicenetworking.googleapis.com; then
  gcloud services vpc-peerings connect \
    --service=servicenetworking.googleapis.com --ranges="$PSA_RANGE" --network="$VPC_NETWORK"
fi

log "Cloud SQL (최초 생성은 수 분 걸린다)"
if ! gcloud sql instances describe "$SQL_INSTANCE" >/dev/null 2>&1; then
  gcloud sql instances create "$SQL_INSTANCE" \
    --database-version=POSTGRES_16 \
    --edition=enterprise \
    --tier="$SQL_TIER" \
    --region="$REGION" \
    --network="projects/${PROJECT_ID}/global/networks/${VPC_NETWORK}" \
    --no-assign-ip \
    --database-flags=timezone=Asia/Seoul
fi
gcloud sql users set-password "$DB_USER" --instance="$SQL_INSTANCE" \
  --password="$(gcloud secrets versions access latest --secret="$DB_PASSWORD_SECRET")"
if ! gcloud sql databases describe "$DB_NAME" --instance="$SQL_INSTANCE" >/dev/null 2>&1; then
  gcloud sql databases create "$DB_NAME" --instance="$SQL_INSTANCE"
fi
SQL_PRIVATE_IP="$(gcloud sql instances describe "$SQL_INSTANCE" --format=json \
  | jq -r '.ipAddresses[] | select(.type == "PRIVATE") | .ipAddress')"
: "${SQL_PRIVATE_IP:?Cloud SQL 인스턴스에 private IP 가 없습니다}"

log "미디어 버킷 (GCS)"
if ! gcloud storage buckets describe "gs://${MEDIA_BUCKET}" >/dev/null 2>&1; then
  gcloud storage buckets create "gs://${MEDIA_BUCKET}" \
    --location="$REGION" --uniform-bucket-level-access --public-access-prevention
fi
gcloud storage buckets add-iam-policy-binding "gs://${MEDIA_BUCKET}" \
  --member="serviceAccount:${API_SA}" --role=roles/storage.objectAdmin >/dev/null

# 인증카드 이미지 저장은 브라우저가 presigned URL 사진을 fetch 로 읽으므로 프론트 origin 에 GET CORS 를 연다.
CORS_FILE="$(mktemp)"
API_ENV_FILE="$(mktemp)"
trap 'rm -f "$CORS_FILE" "$API_ENV_FILE"' EXIT
CORS_ORIGINS_JSON="\"$(echo "$FRONTEND_ORIGINS" | sed 's/,/", "/g')\""
cat >"$CORS_FILE" <<EOF
[{"origin": [${CORS_ORIGINS_JSON}], "method": ["GET"], "responseHeader": ["*"], "maxAgeSeconds": 3600}]
EOF
gcloud storage buckets update "gs://${MEDIA_BUCKET}" --cors-file="$CORS_FILE"

log "HMAC 키 (S3 호환 API 인증)"
# HMAC secret 은 생성 시 한 번만 조회되므로 바로 Secret Manager 에 넣는다.
if ! secret_exists "$HMAC_ACCESS_ID_SECRET"; then
  HMAC_JSON="$(gcloud storage hmac create "$API_SA" --format=json)"
  create_secret "$HMAC_ACCESS_ID_SECRET" "$(jq -r '.metadata.accessId' <<<"$HMAC_JSON")"
  create_secret "$HMAC_SECRET_SECRET" "$(jq -r '.secret' <<<"$HMAC_JSON")"
fi

for secret in "$DB_PASSWORD_SECRET" "$JWT_SECRET_SECRET" "$HMAC_ACCESS_ID_SECRET" "$HMAC_SECRET_SECRET" "$ADMIN_PASSWORD_SECRET"; do
  gcloud secrets add-iam-policy-binding "$secret" \
    --member="serviceAccount:${API_SA}" --role=roles/secretmanager.secretAccessor >/dev/null
done

log "이미지 빌드 (Cloud Build)"
gcloud builds submit "$ROOT_DIR" --tag="$API_IMAGE"

log "API 배포"
# app.media.s3.* / app.admin-seed.* 는 base 프로파일에 placeholder 가 없어 relaxed binding 이름(APP_MEDIA_S3_*, APP_ADMINSEED_*)으로 넘긴다.
cat >"$API_ENV_FILE" <<EOF
SPRING_PROFILES_ACTIVE: "${SPRING_PROFILE}"
DB_URL: "jdbc:postgresql://${SQL_PRIVATE_IP}:5432/${DB_NAME}?sslmode=require"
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
  --memory=1Gi \
  --cpu-boost \
  --env-vars-file="$API_ENV_FILE" \
  --set-secrets="DB_PASSWORD=${DB_PASSWORD_SECRET}:latest,JWT_SECRET=${JWT_SECRET_SECRET}:latest,APP_MEDIA_S3_ACCESSKEY=${HMAC_ACCESS_ID_SECRET}:latest,APP_MEDIA_S3_SECRETKEY=${HMAC_SECRET_SECRET}:latest,APP_ADMINSEED_PASSWORD=${ADMIN_PASSWORD_SECRET}:latest" \
  --network="$VPC_NETWORK" \
  --subnet="$VPC_SUBNET" \
  --vpc-egress=private-ranges-only \
  --allow-unauthenticated

log "완료"
gcloud run services describe "$API_SERVICE" --region="$REGION" --format='value(status.url)'
echo "관리자: ${ADMIN_EMAIL} (비밀번호: gcloud secrets versions access latest --secret=${ADMIN_PASSWORD_SECRET})"
