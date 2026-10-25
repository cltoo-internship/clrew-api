package com.mooncademy.application.config.logger.util

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import org.springframework.http.ResponseEntity

/**
 * 성공 응답 본문 로깅 정책 테스트. (단위 테스트 작성 예시: kotest FunSpec, Spring 컨텍스트 없음)
 *  - BODY_LOGGING_SKIP_PATHS 에 등록된 경로는 본문을 남기지 않는다.
 *  - 큰 본문은 마스킹 파싱 없이 잘린다.
 *  - 최상위 민감 필드는 마스킹된다.
 */
class ResponseInfoDistillerTest : FunSpec(
    {
        val distiller = ResponseInfoDistiller()

        test("스킵 정책에 등록된 경로는 본문을 남기지 않는다") {
            ResponseInfoDistiller.BODY_LOGGING_SKIP_PATHS.forEach { path ->
                val text = distiller.getTextSafely(ResponseEntity.ok(mapOf("data" to "secret-body")), "/api/v1/public$path")
                text shouldContain "<skipped by policy>"
                text shouldNotContain "secret-body"
            }
        }

        test("그 외 경로는 본문을 남긴다") {
            val text = distiller.getTextSafely(ResponseEntity.ok(mapOf("data" to "visible-body")), "/api/v1/client/samples/{id}")
            text shouldContain "visible-body"
        }

        test("5000자를 넘는 본문은 잘린다") {
            val big = mapOf("data" to "x".repeat(20_000))
            val text = distiller.getTextSafely(ResponseEntity.ok(big), "/api/v1/public/samples")
            text shouldContain "... (truncated)"
        }

        test("최상위 민감 필드는 마스킹된다") {
            val text = distiller.getTextSafely(mapOf("password" to "p@ss", "name" to "kim"), "/api/v1/client/x")
            text shouldContain "***MASKED***"
            text shouldNotContain "p@ss"
        }

        test("파일 응답은 본문을 건드리지 않는다") {
            val response = ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=\"a.csv\"")
                .body("a,b,c".toByteArray())
            val text = distiller.getTextSafely(response, "/api/v1/admin/samples/export")
            text shouldContain "body=<skipped>"
        }
    },
)
