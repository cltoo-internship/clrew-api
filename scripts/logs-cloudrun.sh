#!/usr/bin/env bash
# Cloud Run 에 배포된 clrew-api 로그를 Cloud Logging API 로 읽는다.
#
# 사용:
#   PROJECT_ID=my-project ./scripts/logs-cloudrun.sh            최근 로그 조회 (기본 1시간, 200건, 오래된 것 → 최신 순)
#   PROJECT_ID=my-project ./scripts/logs-cloudrun.sh tail       실시간 스트리밍 (gcloud beta 컴포넌트 필요)
#
# 필터 (env):
#   FRESHNESS=30m|1h|1d  조회 기간
#   LIMIT=200            최대 건수
#   SEVERITY=ERROR       이 레벨 이상만 (DEBUG|INFO|WARNING|ERROR|CRITICAL)
#   QUERY="문구"         로그 전체 필드 텍스트 검색
#   REVISION=clrew-api-00012-abc  특정 리비전만
#   RAW=1                가공 없이 JSON 그대로 출력
set -euo pipefail

: "${PROJECT_ID:?PROJECT_ID 를 지정해야 합니다}"

REGION="${REGION:-asia-northeast3}"
API_SERVICE="${API_SERVICE:-clrew-api}"
FRESHNESS="${FRESHNESS:-1h}"
LIMIT="${LIMIT:-200}"
SEVERITY="${SEVERITY:-}"
QUERY="${QUERY:-}"
REVISION="${REVISION:-}"
RAW="${RAW:-}"
MODE="${1:-read}"

if [[ "$MODE" == "tail" ]]; then
  exec gcloud beta run services logs tail "$API_SERVICE" --project="$PROJECT_ID" --region="$REGION"
fi

FILTER="resource.type=\"cloud_run_revision\"
resource.labels.service_name=\"${API_SERVICE}\"
resource.labels.location=\"${REGION}\""
[[ -n "$SEVERITY" ]] && FILTER+=$'\n'"severity>=${SEVERITY}"
[[ -n "$REVISION" ]] && FILTER+=$'\n'"resource.labels.revision_name=\"${REVISION}\""
[[ -n "$QUERY" ]] && FILTER+=$'\n'"\"${QUERY//\"/\\\"}\""

ENTRIES="$(gcloud logging read "$FILTER" \
  --project="$PROJECT_ID" \
  --freshness="$FRESHNESS" \
  --limit="$LIMIT" \
  --order=desc \
  --format=json)"

if [[ -n "$RAW" ]]; then
  jq 'reverse' <<<"$ENTRIES"
  exit 0
fi

# 요청 로그(httpRequest)는 "METHOD URL STATUS latency" 로, 앱 로그는 text/json 메시지로 한 줄씩 찍는다.
jq -r 'reverse[] | [
  .timestamp,
  (.severity // "DEFAULT"),
  (if .httpRequest then "\(.httpRequest.requestMethod) \(.httpRequest.requestUrl) \(.httpRequest.status) \(.httpRequest.latency // "")"
   elif .textPayload then .textPayload
   elif .jsonPayload then (.jsonPayload.message // (.jsonPayload | tostring))
   else "" end)
] | join("  ") + (if .jsonPayload.stack_trace then "\n" + .jsonPayload.stack_trace else "" end)' <<<"$ENTRIES"
