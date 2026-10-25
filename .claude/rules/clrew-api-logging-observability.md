---
paths:
  - "**/logger/**"
  - "**/response/error/**"
  - "**/logback*.xml"
---
# 로깅/관측(Logging/Observability) 백엔드 지식

패키지: `config/logger`, `config/response/error`

- 로그는 `logback-spring.xml` 의 패턴 인코더로 콘솔 + `logs/*.log` 파일에만 남긴다 (Loki 등 수집기 연동 없음). 파일 패턴(`FILE_PATTERN`)에 MDC 의 traceId·httpMethod·uriPattern·httpStatus·durationMs 가 들어간다. 수집기를 붙이려면 encoder 만 JSON(logstash-logback-encoder)으로 바꾸면 된다. 전용 로거는 additivity=false 라 각자 파일/로거명으로만 남는다: `controllerSuccessLogger`(성공), `globalExceptionErrorLogger`(AOP 오류 후처리), `nonThrowingErrorLogger`(DirectLogger), `restTemplateDirectLogger`(외부 API 호출).
- 필터 순서: `MdcLoggingFilter`(HIGHEST_PRECEDENCE, traceId·httpMethod·pathGroup·serviceDomain 주입, 응답에 `X-Trace-Id` 전파) → `GlobalContentCachingFilter`(+1, request body 재참조 가능하게 래핑). Spring Security 를 붙이면 `MdcLoggingFilter` 의 `@Component` 를 떼고 인증 필터 다음에 등록해 memberId 를 읽게 한다.
- MDC 키는 `MdcLoggingFilter` 상수 사용: `httpStatus`, `uriPattern`, `requestUri`, `httpMethod`, `pathGroup`, `serviceDomain`, `traceId`, `memberId`, `durationMs`, `errorCode`, `errorMessage` 등. 성공 경로는 `ApiLoggingAspect.putControllerMdc`, 오류 경로는 `ApiLoggingAspect.putExceptionMdc` / `GlobalExceptionHandler.putExceptionHandlerMdc` 가 채운다.
- `pathGroup` 은 로그 집계 키라 값의 종류(cardinality)를 통제한다. `PathGroupResolver` 가 URI 를 `admin / public / client / api_etc / actuator / swagger / other` 로 수렴시킨다. 새 분류가 필요하면 여기 분기와 `PathGroupResolverTest` 를 같이 고친다.
- `GlobalExceptionHandler` 의 모든 `@ExceptionHandler` 는 반드시 내부 `logError`/`logWarn`(→ MDC 세팅 + `RequestInfoDistiller` request 정보 포함)을 직접 호출한다. AOP 후처리 로그만 믿으면 `logger_name` 이 `globalExceptionErrorLogger` 로 남아 GlobalExceptionHandler 클래스명 검색에서 누락된다. 새 핸들러 추가 시 직접 로그 호출을 빼먹지 마.
- `RequestInfoDistiller.getTextSafely()` 는 request 메서드/URI/헤더(user-agent, authorization, content-type, content-length)/IP/파라미터/바디를 수집하고 민감 필드(`NO_LOGGING_PARAMS`: password 등)는 마스킹한다. 내부가 전부 try-catch 라 로깅 실패가 응답에 영향 주지 않는다. 민감 필드가 늘면 `NO_LOGGING_PARAMS` 에 추가 (응답 마스킹도 같은 목록을 쓴다).
- 성공 로그의 response body 는 `ResponseInfoDistiller.BODY_LOGGING_SKIP_PATHS` 에 등록된 경로(uriPattern 끝부분 비교)에서 스킵된다. 페이지마다 호출되는 GET, 대량/민감 경로를 추가하면 여기에 등록하고 `ResponseInfoDistillerTest` 가 자동으로 검증한다. 5000자 초과 본문은 잘리고, 파일/스트리밍 응답은 본문을 건드리지 않는다.
- 스택트레이스는 `ExceptionDistiller.getEssentialStackTrace` 로 truncate(원인 체인 최대 3단계, 프레임 12개)해서 남긴다. 커스텀 예외로 래핑 시 원본 예외를 cause 로 꼭 전달.
- throw 하지 않고 기록만 남길 때(catch 후 계속 진행, 외부 API 호출 전후)는 `DirectLogger.logNonThrowingError/Warn/Info`, `DirectLogger.logRestTemplateBefore/After/Error` 를 쓴다. 서비스 코드에 `log.info` 를 직접 쓰지 않는다.

- 소스 수정으로 이 문서 내용과 실제 코드가 달라지면(구조·경로·규칙 변경 등), 그 작업에서 이 md도 함께 업데이트해줘.
- 이 md를 수정하면 Cursor용 `.cursor/rules/clrew-api-logging-observability.mdc` 도 같은 내용으로 맞춰줘.
