#!/usr/bin/env bash
# scripts/deploy-cloudrun.sh 가 만든 리소스와 데이터를 전부 지운다. 되돌릴 수 없다 (DB·미디어 파일·비밀값 포함).
#   Cloud Run 서비스 → Cloud SQL 인스턴스 → 미디어 버킷(객체 포함) → HMAC 키 → Secret Manager → 서비스 계정 → Artifact Registry
# 이미 없는 리소스는 건너뛴다. VPC 피어링/예약 IP 대역은 과금이 없고 다른 서비스와 공유될 수 있어 DELETE_VPC_PEERING=1 일 때만 지운다.
#
# 사용: ./scripts/destroy-cloudrun.sh  (확인 프롬프트 없이 지우려면 FORCE=1)
set -euo pipefail

PROJECT_ID="${PROJECT_ID:-clrunners}"
REGION="${REGION:-asia-northeast3}"
AR_REPO="${AR_REPO:-clrew}"
API_SERVICE="${API_SERVICE:-clrew-api}"
SQL_INSTANCE="${SQL_INSTANCE:-clrew-db}"
VPC_NETWORK="${VPC_NETWORK:-default}"
PSA_RANGE="${PSA_RANGE:-google-managed-services-${VPC_NETWORK}}"
MEDIA_BUCKET="${MEDIA_BUCKET:-${PROJECT_ID}-clrew-media}"
SECRETS=(
  "${DB_PASSWORD_SECRET:-clrew-db-password}"
  "${JWT_SECRET_SECRET:-clrew-jwt-secret}"
  "${HMAC_ACCESS_ID_SECRET:-clrew-media-hmac-access-id}"
  "${HMAC_SECRET_SECRET:-clrew-media-hmac-secret}"
  "${ADMIN_PASSWORD_SECRET:-clrew-admin-password}"
)
DELETE_VPC_PEERING="${DELETE_VPC_PEERING:-}"
FORCE="${FORCE:-}"

API_SA="${API_SERVICE}@${PROJECT_ID}.iam.gserviceaccount.com"

log() { printf '\n==> %s\n' "$*"; }

gcloud config set project "$PROJECT_ID" >/dev/null

cat <<EOF
프로젝트 ${PROJECT_ID} 에서 아래를 영구 삭제합니다.
  - Cloud Run 서비스 ${API_SERVICE} (${REGION})
  - Cloud SQL 인스턴스 ${SQL_INSTANCE} (DB 데이터 전체)
  - GCS 버킷 gs://${MEDIA_BUCKET} (업로드된 미디어 전체)
  - ${API_SA} 의 HMAC 키와 서비스 계정
  - Secret Manager: ${SECRETS[*]}
  - Artifact Registry 저장소 ${AR_REPO} (${REGION})
EOF
[[ -n "$DELETE_VPC_PEERING" ]] && echo "  - VPC 피어링 및 예약 대역 ${PSA_RANGE} (${VPC_NETWORK})"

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

log "서비스 계정"
if gcloud iam service-accounts describe "$API_SA" >/dev/null 2>&1; then
  gcloud iam service-accounts delete "$API_SA" --quiet
fi

log "Artifact Registry"
if gcloud artifacts repositories describe "$AR_REPO" --location="$REGION" >/dev/null 2>&1; then
  gcloud artifacts repositories delete "$AR_REPO" --location="$REGION" --quiet
fi

if [[ -n "$DELETE_VPC_PEERING" ]]; then
  log "VPC 피어링 / 예약 대역"
  # Cloud SQL 삭제 직후에는 피어링이 아직 사용 중으로 남아 실패할 수 있다. 실패하면 몇 분 뒤 다시 돌린다.
  if gcloud services vpc-peerings list --network="$VPC_NETWORK" --format='value(service)' | grep -q servicenetworking.googleapis.com; then
    gcloud services vpc-peerings delete --service=servicenetworking.googleapis.com --network="$VPC_NETWORK" --quiet
  fi
  if gcloud compute addresses describe "$PSA_RANGE" --global >/dev/null 2>&1; then
    gcloud compute addresses delete "$PSA_RANGE" --global --quiet
  fi
fi

log "완료"
