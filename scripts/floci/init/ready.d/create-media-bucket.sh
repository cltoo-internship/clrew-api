#!/bin/sh
# Floci 가 뜬 뒤 미디어 버킷이 없으면 만든다. persistent 모드라 재기동 시에도 다시 돌지만 이미 있으면 건너뛴다.
set -eu

BUCKET="${MEDIA_S3_BUCKET:-clrew-media}"
ENDPOINT="http://localhost:4566"

if ! aws --endpoint-url "$ENDPOINT" s3api head-bucket --bucket "$BUCKET" >/dev/null 2>&1; then
  aws --endpoint-url "$ENDPOINT" s3api create-bucket --bucket "$BUCKET"
fi
