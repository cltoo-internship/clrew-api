package com.mooncademy.application.config.logger.util

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain

class ExceptionDistillerTest : FunSpec(
    {
        test("원인 체인은 최대 3단계까지만 남기고 나머지는 truncated 표시") {
            val e4 = IllegalStateException("level4")
            val e3 = IllegalArgumentException("level3", e4)
            val e2 = RuntimeException("level2", e3)
            val e1 = RuntimeException("level1", e2)

            val text = ExceptionDistiller.getEssentialStackTrace(e1)
            text shouldContain "level1"
            text shouldContain "level2"
            text shouldContain "level3"
            text shouldNotContain "level4"
            text shouldContain "cause chain truncated"
        }

        test("각 원인마다 스택 프레임은 12개까지만 남긴다") {
            val text = ExceptionDistiller.getEssentialStackTrace(RuntimeException("deep"))
            val frameCount = text.lines().count { it.startsWith("\tat ") }
            (frameCount <= 12) shouldBe true
        }

        test("getAllCauses 는 cause 가 없으면 빈 문자열") {
            ExceptionDistiller.getAllCauses(RuntimeException("alone")) shouldBe ""
        }
    },
)
