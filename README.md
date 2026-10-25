# creative-tour-api-boilerplate

> Kotlin + Spring Boot 3 백엔드 보일러플레이트. 도메인·인증 없이 공통 골격만 들어 있다.

[![Kotlin](https://img.shields.io/badge/Kotlin-1.9.22-%23E47262.svg)](https://kotlinlang.org/)
[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://openjdk.java.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.3-brightgreen.svg)](https://spring.io/projects/spring-boot)

## 무엇이 들어 있나

| 영역 | 내용 | 위치 |
| --- | --- | --- |
| 응답 봉투 | `ApiResponse` / `ApiResponseUtil` (success·fail·error), `CustomPageImpl` | `util/ApiResponseUtil.kt`, `config/response/success` |
| 예외 처리 | `AppException`(도메인 예외 부모) + `GlobalExceptionHandler`(validation·DB 무결성·404·405·500 공통 처리), `ErrorCode` | `config/response/error`, `config/response/common/enums` |
| 로깅 | 요청/응답 자동 로그(`ApiLoggingAspect`), MDC 주입(`MdcLoggingFilter`), throw 없는 기록용 `DirectLogger`, 용도별 파일 로그(`logback-spring.xml`) | `config/logger`, `config/response/error/DirectLogger.kt` |
| DB | PostgreSQL + JPA(ddl-auto: update) + JPA Auditing + QueryDSL(kapt) + 커스텀 Dialect(string_agg 계열) | `config/database` |
| 웹 | CORS(환경변수), UTF-8, i18n(`X-Creative-Tour-Language` 헤더), Swagger UI | `config/web`, `config/locale`, `resources/i18n` |
| 예시 | 헬스체크 컨트롤러, `BaseTimeEntity`, 유틸(날짜/문자열/마스킹/IP/트랜잭션 커밋 후 실행) | `module/common`, `util` |
| 테스트 | kotest + mockk 단위 테스트 예시 | `src/test` |

들어 있지 않은 것: 로그인/인증(Spring Security·JWT·OAuth2), 회원/상품/예약/결제 등 모든 도메인, Flyway(스키마는 ddl-auto 가 만든다), AWS Rekognition, Redis, RabbitMQ, MongoDB, Config Server, 메일, Firebase, 외부 결제/여행 API, Loki 등 로그 수집기 연동.

## 기술 스택

- Kotlin 1.9.22 / Java 21 / Spring Boot 3.2.3 / Gradle 8.5
- Spring Web, Validation, Data JPA, AOP, Actuator
- PostgreSQL 42.7.4, QueryDSL 5.0.0 (jakarta), hypersistence-utils 3.9.1
- springdoc-openapi 2.6.0
- 테스트: kotest 5.7.2, mockk 1.13.9, mockito-kotlin 5.3.1, spring-boot-starter-test

## 시작하기

### 준비물

- JDK 21
- PostgreSQL 13+ (로컬 DB 하나: 기본값 `creative_tour`)

### 실행

```bash
# DB 접속 정보 (생략하면 localhost:5432/creative_tour, postgres/postgres)
export DB_URL=jdbc:postgresql://localhost:5432/creative_tour
export DB_USERNAME=postgres
export DB_PASSWORD=postgres

./gradlew bootRun            # 프로파일 생략 시 local
./gradlew bootRun --args='--spring.profiles.active=dev'
```

- 헬스체크: `GET http://localhost:8080/api/v1/public/healths`
- Swagger UI: `http://localhost:8080/swagger`
- Actuator: `http://localhost:8080/actuator/health`, `/actuator/info`

### 빌드 / 테스트

```bash
./gradlew build              # 컴파일 + 단위 테스트 + jar
./gradlew test               # 단위 테스트만 (kotest, Spring 컨텍스트 없음)
```

산출물: `build/libs/creative-tour-api-boilerplate-0.0.1-SNAPSHOT.jar`

```bash
docker build -t creative-tour-api-boilerplate .
docker run -p 8080:8080 -e SPRING_PROFILES_ACTIVE=prod -e DB_URL=... -e DB_USERNAME=... -e DB_PASSWORD=... creative-tour-api-boilerplate
```

## 새 도메인 추가하는 순서

1. 엔터티 작성 → 기동 시 `spring.jpa.hibernate.ddl-auto: update` 가 테이블을 만든다 (id BIGSERIAL, created_at/updated_at, soft delete 는 deleted_at). 운영에 올릴 때는 validate + 마이그레이션 도구로 전환.
2. 패키지 생성: `module/{도메인}/` 아래 `entity`, `repository`, `repositoryimpl`(QueryDSL), `dto`, `service`, `bo`(여러 서비스가 공유하는 로직), `api/{public|client|admin}`, `exception`, `enums`
3. 엔터티: `@Id @GeneratedValue(IDENTITY) var id: Long? = null`, 공통 컬럼은 `BaseTimeEntity` 상속
4. 예외: `sealed class SampleException : AppException(...)` → `GlobalExceptionHandler` 가 자동 처리
5. 컨트롤러: `/api/v1/{public|client|admin}/samples`, 응답은 `ApiResponseUtil.*` 로 봉투에 담기, 요청 DTO 는 `@Valid`
6. 조회는 QueryDSL + `@QueryProjection` DTO, 저장은 JPA

세부 규칙(엔터티·피벗 테이블·flush 순서·native SQL·테스트)은 `.claude/rules/*.md` / `.cursor/rules/*.mdc` 참고.

## 로그

- `logs/application-error.log` : 전체 ERROR
- `logs/controller-success.log` : 컨트롤러 성공 요청/응답 (`ApiLoggingAspect`)
- `logs/global-exception-error.log` : `GlobalExceptionHandler` 가 처리한 오류
- `logs/non-throwing-error.log` : `DirectLogger` 로 남긴 기록
- `logs/rest-template-direct.log` : 외부 API 호출 전후 (`DirectLogger.logRestTemplate*`)

모든 프로파일에서 콘솔 + 위 파일로만 남긴다 (Loki 같은 수집기 연동 없음). 파일 패턴에 MDC(traceId·httpMethod·uriPattern·httpStatus·durationMs)가 포함된다.
모든 응답에 `X-Trace-Id` 헤더가 붙고 로그의 `traceId` 와 같다.

## 코드 스타일

- `.editorconfig` 참고 (4 spaces, 120 cols, 와일드카드 import 금지)
- 로그: 서비스 코드에 `log.info` 를 쓰지 않는다. CRUD 로그는 AOP 가, throw 없이 남길 기록은 `DirectLogger` 가 담당.
