#!/usr/bin/env bash
# scripts/deploy-cloudrun.sh 가 만든 리소스와 데이터를 전부 지운다. 되돌릴 수 없다 (DB·미디어 파일·비밀값 포함).
#   Cloud Run 서비스 → Cloud SQL 인스턴스 → 미디어 버킷(객체 포함) → HMAC 키 → Secret Manager
#   → GitHub Actions 배포 인증(WIF 풀/프로바이더, 배포 서비스 계정) → API 서비스 계정 → Artifact Registry
# 이미 없는 리소스는 건너뛴다. 프로젝트 자체와 켜 둔 API 는 남긴다.
#
# 다시 만들 때 주의
#   - Cloud SQL 인스턴스 이름은 삭제 후 최대 1주일 동안 다시 쓸 수 없다. 그 안에 다시 배포하려면 SQL_INSTANCE 를 다른 이름으로 넘긴다.
#   - WIF 풀/프로바이더는 30일간 soft delete 로 남는다. deploy-cloudrun.sh 가 같은 ID 면 복구(undelete)해서 다시 쓴다.
#
# 사용: ./scripts/destroy-cloudrun.sh  (확인 프롬프트 없이 지우려면 FORCE=1)
set -euo pipefail

PROJECT_ID="${PROJECT_ID:-clrunners-api}"
REGION="${REGION:-asia-northeast3}"
AR_REPO="${AR_REPO:-clrew}"
API_SERVICE="${API_SERVICE:-clrew-api}"
API_SA_NAME="${API_SA_NAME:-clrew-api-sa}"
SQL_INSTANCE="${SQL_INSTANCE:-clrew-db}"
MEDIA_BUCKET="${MEDIA_BUCKET:-${PROJECT_ID}-clrew-media}"
SECRETS=(
  "${DB_PASSWORD_SECRET:-clrew-db-password}"
  "${JWT_SECRET_SECRET:-clrew-jwt-secret}"
  "${HMAC_ACCESS_ID_SECRET:-clrew-hmac-access-id}"
  "${HMAC_SECRET_SECRET:-clrew-hmac-secret}"
  "${ADMIN_PASSWORD_SECRET:-clrew-admin-password}"
)
WIF_POOL="${WIF_POOL:-github}"
DEPLOYER_SA_NAME="${DEPLOYER_SA_NAME:-github-deployer}"
FORCE="${FORCE:-}"

# 사용자의 gcloud 기본 프로젝트(gcloud config)를 바꾸지 않고 이 스크립트 안에서만 프로젝트를 고정한다.
export CLOUDSDK_CORE_PROJECT="$PROJECT_ID"

API_SA="${API_SA_NAME}@${PROJECT_ID}.iam.gserviceaccount.com"
DEPLOYER_SA="${DEPLOYER_SA_NAME}@${PROJECT_ID}.iam.gserviceaccount.com"

log() { printf '\n==> %s\n' "$*"; }

cat <<EOF
프로젝트 ${PROJECT_ID} 에서 아래를 영구 삭제합니다.
  - Cloud Run 서비스 ${API_SERVICE} (${REGION})
  - Cloud SQL 인스턴스 ${SQL_INSTANCE} (DB 데이터 전체, 같은 이름은 최대 1주일간 다시 못 씀)
  - GCS 버킷 gs://${MEDIA_BUCKET} (업로드된 미디어 전체)
  - ${API_SA} 의 HMAC 키와 서비스 계정
  - Secret Manager: ${SECRETS[*]}
  - GitHub Actions 배포 인증: WIF 풀 ${WIF_POOL}, 서비스 계정 ${DEPLOYER_SA} (삭제 후 main 머지 배포가 실패한다)
  - Artifact Registry 저장소 ${AR_REPO} (${REGION})
EOF

if [[ -z "$FORCE" ]]; then
  read -r -p "계속하려면 프로젝트 ID(${PROJECT_ID})를 입력하세요: " answer
  [[ "$answer" == "$PROJECT_ID" ]] || { echo "취소했습니다."; exit 1; }
fi

log "Cloud Run 서비스"
if gcloud run services describe "$API_SERVICE" --region="$REGION" >/dev/null 2>&1; then
  gcloud run services delete "$API_SERVICE" --region="$REGION" --quiet
fi

log "Cloud SQL 인스턴스 (수 분 걸린다)"
if gcloud sql instances describe "$SQL_INSTANCE" >/dev/null 2>&1; then
  gcloud sql instances patch "$SQL_INSTANCE" --no-deletion-protection --quiet >/dev/null
  gcloud sql instances delete "$SQL_INSTANCE" --quiet
fi

log "미디어 버킷"
if gcloud storage buckets describe "gs://${MEDIA_BUCKET}" >/dev/null 2>&1; then
  gcloud storage rm --recursive "gs://${MEDIA_BUCKET}" --quiet
fi

log "HMAC 키"
# ACTIVE 키는 바로 지울 수 없어 INACTIVE 로 바꾼 뒤 지운다.
for access_id in $(gcloud storage hmac list --service-account="$API_SA" --all --format='value(accessId)' 2>/dev/null); do
  gcloud storage hmac update "$access_id" --deactivate >/dev/null 2>&1 || true
  gcloud storage hmac delete "$access_id"
done

log "Secret Manager"
for secret in "${SECRETS[@]}"; do
  if gcloud secrets describe "$secret" >/dev/null 2>&1; then
    gcloud secrets delete "$secret" --quiet
  fi
done

log "GitHub Actions 배포 인증 (WIF 풀, 배포 서비스 계정)"
# 풀을 지우면 안의 프로바이더도 함께 soft delete 된다.
if [[ "$(gcloud iam workload-identity-pools describe "$WIF_POOL" --location=global --format='value(state)' 2>/dev/null || true)" == "ACTIVE" ]]; then
  gcloud iam workload-identity-pools delete "$WIF_POOL" --location=global --quiet
fi
if gcloud iam service-accounts describe "$DEPLOYER_SA" >/dev/null 2>&1; then
  gcloud iam service-accounts delete "$DEPLOYER_SA" --quiet
fi

log "API 서비스 계정"
if gcloud iam service-accounts describe "$API_SA" >/dev/null 2>&1; then
  gcloud iam service-accounts delete "$API_SA" --quiet
fi

log "Artifact Registry"
if gcloud artifacts repositories describe "$AR_REPO" --location="$REGION" >/dev/null 2>&1; then
  gcloud artifacts repositories delete "$AR_REPO" --location="$REGION" --quiet
fi

log "완료"
