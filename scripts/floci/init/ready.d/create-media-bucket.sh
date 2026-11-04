#!/bin/sh
# Floci 가 뜬 뒤 미디어 버킷이 없으면 만든다. persistent 모드라 재기동 시에도 다시 돌지만 이미 있으면 건너뛴다.
# 인증카드 이미지 저장은 브라우저가 사진을 fetch 로 읽으므로 프론트 origin 에 CORS 를 연다. 기존 버킷에도 적용되도록 매번 설정한다.
set -eu

BUCKET="${MEDIA_S3_BUCKET:-clrew-media}"
ENDPOINT="http://localhost:4566"

if ! aws --endpoint-url "$ENDPOINT" s3api head-bucket --bucket "$BUCKET" >/dev/null 2>&1; then
  aws --endpoint-url "$ENDPOINT" s3api create-bucket --bucket "$BUCKET"
fi

aws --endpoint-url "$ENDPOINT" s3api put-bucket-cors --bucket "$BUCKET" --cors-configuration '{
  "CORSRules": [
    {
      "AllowedOrigins": ["http://localhost:3000", "http://localhost:3001"],
      "AllowedMethods": ["GET"],
      "AllowedHeaders": ["*"],
      "MaxAgeSeconds": 3600
    }
  ]
}'
