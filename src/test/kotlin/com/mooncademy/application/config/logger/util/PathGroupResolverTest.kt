package com.mooncademy.application.config.logger.util

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class PathGroupResolverTest : FunSpec(
    {
        test("URL 규칙(/api/v1/{public|client|admin}/...)에 따라 pathGroup 이 정해진다") {
            PathGroupResolver.resolvePathGroup("/api/v1/public/healths") shouldBe "public"
            PathGroupResolver.resolvePathGroup("/api/v1/client/samples/1") shouldBe "client"
            PathGroupResolver.resolvePathGroup("/api/v1/admin/samples") shouldBe "admin"
            PathGroupResolver.resolvePathGroup("/api/v1/samples") shouldBe "api_etc"
            PathGroupResolver.resolvePathGroup("/actuator/health") shouldBe "actuator"
            PathGroupResolver.resolvePathGroup("/swagger/index.html") shouldBe "swagger"
            PathGroupResolver.resolvePathGroup("/favicon.ico") shouldBe "other"
            PathGroupResolver.resolvePathGroup("") shouldBe "other"
        }

        test("serviceDomain 은 admin / api / platform 으로 수렴한다") {
            PathGroupResolver.resolveServiceDomain("/api/v1/admin/samples") shouldBe "admin"
            PathGroupResolver.resolveServiceDomain("/api/v1/public/healths") shouldBe "api"
            PathGroupResolver.resolveServiceDomain("/actuator/health") shouldBe "platform"
            PathGroupResolver.resolveServiceDomain("") shouldBe "unknown"
        }
    },
)
