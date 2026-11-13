import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

/*
 * clrew 백엔드 (Spring Boot).
 * - 도메인(상품/예약/회원/결제 등), 인증(Spring Security/JWT/OAuth2), 외부 연동(AWS Rekognition, Expedia, Toss,
 *   Firebase, RabbitMQ, Redis, MongoDB, Config Server, MobileOK/JSP) 은 아직 없다.
 */
plugins {
    id("org.springframework.boot") version "3.2.3"
    id("io.spring.dependency-management") version "1.1.4"

    kotlin("jvm") version "1.9.22"
    kotlin("plugin.spring") version "1.9.22"
    kotlin("plugin.jpa") version "1.9.22"
    kotlin("kapt") version "1.9.22"

    id("com.diffplug.spotless") version "8.10.4"
}

group = "com.mooncademy"
version = "0.0.1-SNAPSHOT"

java {
    sourceCompatibility = JavaVersion.VERSION_21
}

// Hibernate 가 프록시(지연 로딩)를 만들 수 있게 엔터티/스프링 빈 클래스를 open 으로 (코틀린 기본 final 해제)
allOpen {
    annotation("jakarta.persistence.Entity")
    annotation("jakarta.persistence.MappedSuperclass")
    annotation("jakarta.persistence.Embeddable")
    annotation("org.springframework.stereotype.Controller")
    annotation("org.springframework.stereotype.Service")
    annotation("org.springframework.stereotype.Repository")
    annotation("org.springframework.boot.autoconfigure.SpringBootApplication")
    annotation("org.springframework.context.annotation.Configuration")
}

repositories {
    mavenCentral()
}

dependencies {
    // Spring Boot
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-aop")
    implementation("org.springframework.boot:spring-boot-starter-actuator")

    // prod 콘솔 로그를 JSON 으로 내보내 Cloud Logging 이 severity 를 인식하게 한다 (logback-spring.xml)
    implementation("net.logstash.logback:logstash-logback-encoder:7.4")

    // Auth
    implementation("org.springframework.boot:spring-boot-starter-security")
    implementation("org.springframework.boot:spring-boot-starter-oauth2-resource-server")

    implementation(platform("software.amazon.awssdk:bom:2.57.3"))
    implementation("software.amazon.awssdk:s3")
    implementation("software.amazon.awssdk:url-connection-client")

    // Kotlin
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
    implementation("org.jetbrains.kotlin:kotlin-reflect")

    // DB: PostgreSQL (스키마는 JPA ddl-auto 가 만든다. Flyway 등 마이그레이션 도구는 필요해질 때 붙인다)
    runtimeOnly("com.h2database:h2")
    runtimeOnly("org.postgresql:postgresql:42.7.4")

    // JSON 컬럼(jsonb) 매핑 등 Hibernate 6.3+ 보조 타입
    implementation("io.hypersistence:hypersistence-utils-hibernate-63:3.9.1")

    // QueryDSL (jakarta). Q 클래스는 kapt 가 build/generated/source/kapt 에 생성한다.
    implementation("com.querydsl:querydsl-jpa:5.0.0:jakarta")
    kapt("com.querydsl:querydsl-apt:5.0.0:jakarta")
    kapt("org.springframework.boot:spring-boot-configuration-processor")

    implementation("jakarta.persistence:jakarta.persistence-api")
    implementation("jakarta.annotation:jakarta.annotation-api")

    // API 문서 (http://localhost:8080/swagger)
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.6.0")

    // Cloud Run -> Cloud SQL 연결용 커넥터
    runtimeOnly("com.google.cloud.sql:postgres-socket-factory:1.21.0")

    // Test: kotest + mockk (단위 테스트). Spring 컨텍스트 테스트는 spring-boot-starter-test.
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("io.kotest:kotest-runner-junit5:5.7.2")
    testImplementation("io.kotest:kotest-assertions-core:5.7.2")
    testImplementation("io.kotest.extensions:kotest-extensions-spring:1.1.3")
    testImplementation("io.mockk:mockk:1.13.9")
    testImplementation("org.mockito.kotlin:mockito-kotlin:5.3.1")
}

tasks.withType<KotlinCompile> {
    kotlinOptions {
        freeCompilerArgs += "-Xjsr305=strict"
        javaParameters = true
        jvmTarget = "21"
    }
}

spotless {
    kotlin {
        target("src/**/*.kt")
        ktlint("1.8.0").setEditorConfigPath("$rootDir/.editorconfig")
    }
    kotlinGradle {
        target("*.gradle.kts")
        ktlint("1.8.0").setEditorConfigPath("$rootDir/.editorconfig")
    }
}

tasks.withType<Test> {
    useJUnitPlatform()
}

// /actuator/info 의 build.* (버전/빌드 시각) — META-INF/build-info.properties 생성
springBoot {
    buildInfo()
}
