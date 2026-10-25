프로젝트 성격
- 이 프로젝트는 clrew 백엔드다. 아직 도메인·인증·외부 연동이 없고, 공통 응답/예외/파일 로깅/JPA·QueryDSL 골격만 있다. 스키마는 `ddl-auto: update` 가 만들고 Flyway 같은 마이그레이션 도구는 없다.
- 새 도메인은 `module/{도메인}/` 아래 `entity`, `repository`, `repositoryimpl`(QueryDSL), `dto`, `service`, `bo`(여러 서비스가 공유하는 로직), `api/{public|client|admin}`, `exception`, `enums` 로 나눈다.
- URL 은 `/api/v1/{public|client|admin}/{도메인 복수형}` 으로 짓는다. public 은 인증 없음, client 는 로그인 사용자(인증을 붙일 때), admin 은 관리자.
- 함수·변수명은 가급적 테이블명·컬럼명 그대로 사용해줘. 테이블명이 아닌 도메인 용어를 만들어 쓸 때는 그 의미를 주석으로 남겨줘.

작업 전 확인
- 백엔드와 관련 프론트 프로젝트를 함께 건드릴 때는 각 프로젝트의 `.cursor/rules/*.mdc` 와 `.claude/rules/*.md` 를 먼저 확인해줘.
- 이미 있는 공통 코드(ApiResponseUtil, AppException, DirectLogger, DateTimeUtils 등)가 맞고 재사용 가능하면 새로 만들지 말고 활용해줘.

주석
- 코드 자체로 직관적으로 이해하기 어려운 곳은 꼭 주석을 달아주고, 나머지는 판단하에 달아줘.
- 주석에서 함수·호출부를 언급할 때는 리시버까지 포함한 정확한 이름으로 써줘. 예: `deleteAllBySampleId`라고만 쓰면 어느 repository 인지 모호하니 `sampleTagRepository.deleteAllBySampleId`처럼 명시.
- 동시성·장애 시나리오 주석은 추상적으로 쓰지 말고 "1번 트랜잭션이 ~까지 커밋 → 2번 트랜잭션이 ~하다 충돌"처럼 행위자에 번호를 붙인 구체적 시퀀스 예시로 써줘.

작업 완료 후
- 작업 완료 후 컴파일/빌드는 내가 직접 하니까 하지 마. 나한테 빌드하라고 만 얘기해줘.

커밋 메시지
- 커밋 메시지에는 작업 배경, 주요 변경사항, 상세 구현, 변경 유형, 영향 범위를 써줘.

응답 / 예외
- 컨트롤러 응답은 항상 `ApiResponseUtil` 로 봉투(`ApiResponse`)에 담아 `ResponseEntity<ApiResponse<T>>` 로 내려줘. 성공 문구는 도메인별 `XxxMessage` object 에 상수로 둔다.
- 도메인 예외는 `sealed class XxxException(...) : AppException(statusCode, message, cause, errorCode)` 로 만들고 세부 예외를 nested class 로 둔다. `GlobalExceptionHandler.appException` 이 statusCode/errorCode 를 그대로 써서 응답하므로 전용 응답 형식이 필요할 때만 핸들러를 추가한다.
- `GlobalExceptionHandler` 에 핸들러를 추가하면 반드시 내부 `logError`/`logWarn` 을 직접 호출해줘 (AOP 후처리 로그만 믿으면 logger_name 이 달라져 검색에서 누락된다). 클라이언트 입력 오류(400 계열)는 logWarn, 서버 책임 오류는 logError.

Validation
- 요청 DTO 유효성 검사는 `GlobalExceptionHandler`의 처리 방식을 확인하고, `@Valid`(RequestBody) 또는 `@Validated`(RequestParam/PathVariable, 컨트롤러 클래스에 부착) 를 적용해줘.
- 검증은 가급적 프레임워크 어노테이션(jakarta validation, 필요 시 커스텀 어노테이션)으로 처리해줘. 어노테이션으로 표현하기 어려운 검증 로직은 서비스 안에 흩뿌리지 말고 가급적 별도 validator 클래스로 분리해줘.

글자 길이
- 글자 길이 지침이 있으면 프론트 폼은 지침에 딱 맞추고, DTO 는 지침보다 약간 여유(예: 130 → 130~133), DB varchar 는 그보다 더 넉넉하게 잡아줘.

엔터티
- 엔터티 만들 때 table 과 똑같이 not null 이면 not null 로 해줘. 기본 값도 맞춰줘.
- 굳이 @Column 에 nullable 정보 넣지마. 이건 DDL 에서만 쓰는데, 코드에서는 DDL 안써(ddl-auto: validate). 중요한 건, val quantity: Int = 0, 이런거야 테이블이 not null 인지 디폴트가 0인지 null 인지 이걸, 엔터티, DTO 서로 맞춰줘.
- 엔터티 id는 `@Id`, `@GeneratedValue(strategy = GenerationType.IDENTITY)`, `@Column(name = "id")` 패턴을 쓰되 `var id: Long? = null`로 만들어줘.
- created_at / updated_at 이 있는 테이블은 `BaseTimeEntity` 를 상속해줘. soft delete 는 `deletedAt: LocalDateTime?` 컬럼을 직접 둔다.
- 연관관계 매핑(`@ManyToOne`/`@OneToMany`/`@OneToOne`)은 필요할 때만 쓰고, 아니면 id 컬럼 직접 보유(예: `sampleGroupId: Long`)로 해줘. EAGER는 쓰지 말고 매핑을 걸 때는 LAZY로.
  - 매핑이 맞는 경우: 집계 루트 중심의 폼 "세트 저장" CRUD + 상세 그래프 조회(fetch join, cascade로 부모-자식 생명주기 관리)가 실제로 있는 도메인.
  - id-only가 맞는 경우: 그래프 탐색 없이 QueryDSL 명시적 조인 + `@QueryProjection` DTO로만 조회하고, 대량 배치·`runAfterTransactionCommit` 등 트랜잭션 밖 실행 지점이 많은 도메인. 탐색 안 하는 매핑은 LAZY여도 이점이 없고 N+1·`LazyInitializationException`·soft delete 미필터(`group.children`이 deleted_at 무시) 위험만 남는다.
  - 조인 자체는 매핑 없이도 QueryDSL `join().on(id 비교)`으로 충분하다 — 매핑은 "조인용"이 아니라 "객체 그래프 탐색용"으로만 판단해줘.

DB 스키마
- 현재는 `spring.jpa.hibernate.ddl-auto: update` 로 엔터티에서 테이블을 만든다. 운영에 올릴 때는 validate 로 바꾸고 마이그레이션 도구(Flyway 등)를 붙인다. 유니크 제약·인덱스·CHECK 는 엔터티 `@Table(uniqueConstraints/indexes)` 또는 직접 SQL 로 추가한다.
- id 는 `BIGSERIAL PRIMARY KEY` (엔터티 IDENTITY).
- 웬만해서는 foreign key를 만들지 않아.
- 보통 soft delete를 사용하지만, 피벗테이블 성격이면 hard delete를 사용해줘.
- soft delete에서 `deleted_by`는 특별히 요청하지 않는 한 넣지 마.
- `deleted_at`이 있으면 별도의 deleted boolean은 만들지 마.
- 피벗테이블은 전체 삭제 후 전체 등록보다 기존 id가 존재하면 업데이트하는 방향을 우선해줘.
- 새 유니크/CHECK 제약을 추가하면 `GlobalExceptionHandler.dataIntegrityException` 의 when 분기와 i18n 문구(`data.integrity.*`)도 같이 추가해줘.

트랜잭션 isolation (JPA)
- PostgreSQL 기본은 `READ COMMITTED`다. Spring/`@Transactional`에서 isolation을 따로 올리지 않고, JPA 작업도 이 전제로 짜줘.
- `@Transactional` 안에서도 statement마다 최신 committed 스냅샷을 본다. 같은 트랜잭션에서 SELECT 두 번 하면 그 사이 커밋된 다른 트랜잭션 결과가 보일 수 있다 (non-repeatable / phantom read). REPEATABLE READ처럼 트랜잭션 시작 스냅샷이 고정된다고 가정하지 마.
- Hibernate 1차 캐시에 이미 올라간 엔터티는 DB가 바뀌어도 메모리 값이 남을 수 있다. 같은 트랜잭션에서 최신 DB 값이 필요하면 다시 조회하거나 `refresh`를 고려해.
- 동시성 방어는 isolation을 올리는 것보다 유니크 제약·`flush()` 순서·필요한 곳의 비관적 락(`PESSIMISTIC_WRITE`)을 우선해. `@Transactional(isolation = REPEATABLE_READ|SERIALIZABLE)`는 serialization failure(`40001`)를 감수할 이유가 있을 때만, 요청 받은 범위에 한정해서 써.

피벗테이블 저장 기본 방침
- 어드민 폼처럼 "세트 전체 저장"이고 last-write-wins가 허용되는 경우를 기본 전제로 한다.
- 저장 방식은 백엔드에서 자연키(a_id, b_id)로 기존 연결을 전부 조회한 뒤 diff 하는 방식을 기본으로 해줘: 요청에 없으면 delete, 있으면 기존 id 재사용해 update, 새로 생겼으면 insert.
- 전체 delete 후 insertAll은 쓰지 마 (id 낭비, created_at 유실, flush 순서 유니크 위반 유발).
- 프론트가 들고 온 피벗 row id를 저장의 진실의 원천으로 쓰지 마 (stale id, 타 row 덮어쓰기 위험). id는 표시용으로만 내려주고 저장은 자연키로 판단해줘.
- 동시성 방어는 코드가 아니라 `(a_id, b_id)` 유니크 제약이 최종 안전망이다. 충돌 시 duplicate key 예외를 사용자 에러로 안내하는 정도면 충분하고, "두 번 넣어도 무해"한 단건 추가는 아래 "피벗테이블 중복 무시 insert" 방식으로 해줘.

피벗테이블 중복 무시 insert (전체 공통 지침)
- 피벗테이블에 "이미 있으면 조용히 무시"로 단건을 넣을 때는 반드시 `INSERT ... ON CONFLICT (a_id, b_id) DO NOTHING` native query(`@Modifying(flushAutomatically = true) @Query(nativeQuery = true)`, 파라미터 바인딩)로 해줘. 예외가 아예 안 나므로 상위 트랜잭션과 원자성이 유지되고 커넥션도 하나만 쓴다.
- `@Transactional(propagation = REQUIRES_NEW)` + `DataIntegrityViolationException` catch + `setRollbackOnly()` 로 중복을 삼키는 패턴은 금지. 이유:
  - 자기 데드락: 1번 트랜잭션(outer)이 같은 키의 row 를 delete/update 해서 미커밋 상태로 들고 있음 → 2번 트랜잭션(REQUIRES_NEW, 다른 커넥션)이 같은 키를 INSERT → PostgreSQL 은 유니크 인덱스의 미커밋 변경이 끝날 때까지 2번을 대기시킴 → 1번은 애플리케이션 코드에서 2번 반환을 기다림. 커넥션이 달라 PG 데드락 감지도 안 되고 lock timeout 까지 둘 다 멈춘다.
  - 원자성 깨짐: inner 가 먼저 커밋되므로 이후 outer 가 롤백되면 피벗 row 만 남아 고아가 된다 (FK 없음). "outer 실패 시 inner 도 같이 롤백" 은 성립하지 않는다.
  - 요청당 커넥션 2개 점유 → 동시 저장이 몰리면 Hikari 풀이 먼저 마른다.
  - 같은 클래스 내부에서 호출하면 프록시를 안 타 REQUIRES_NEW 자체가 적용되지 않는다.
- REQUIRES_NEW 없이 catch 만 하는 것도 답이 아니다. PostgreSQL 은 statement 하나가 실패하면 그 트랜잭션을 abort 상태로 만들어 이후 statement 가 전부 `current transaction is aborted` 로 실패한다.
- `ON CONFLICT` 대상 컬럼에는 실제 유니크 제약/인덱스가 있어야 한다 (없으면 SQL 오류). 없으면 중복 데이터 정리 → 유니크 제약 추가를 먼저 해줘.
- native INSERT 는 영속성 컨텍스트를 거치지 않으므로 ① 엔터티 기본값(created_at, order_num 등)은 SQL 에 직접 넣고 ② 같은 트랜잭션에서 앞서 remove 한 row 가 있으면 `flushAutomatically = true` 로 DELETE 를 먼저 반영해 "지우고 같은 조합 재추가" 가 conflict 로 무시되지 않게 하고 ③ 이미 초기화된 lazy 컬렉션에는 새 row 가 안 보이므로 다시 조회해서 써줘.
- 충돌한 쪽의 페이로드(부가 컬럼)를 이번 요청 값으로 덮어야 하면 `DO NOTHING` 이 아니라 `DO UPDATE SET ...` 를 쓰되, last-write-wins 가 허용되는 어드민 폼에 한정해줘. 그 외에는 위 "자연키 diff 후 update" 방식 + 유니크 제약 안전망 + duplicate key 사용자 에러 안내가 기본이다.

피벗테이블 유니크 제약 + JPA flush 순서
- Hibernate는 flush 시 SQL을 코드 순서가 아니라 정해진 액션 순서로 실행해서 INSERT가 DELETE보다 먼저 나간다. 그래서 유니크 제약이 있는 피벗테이블에서 같은 `@Transactional` 안에 "기존 연결 삭제 → 새 연결 insert" 코드를 짜면, 삭제될 row가 점유 중인 유니크 값을 신규 row가 가져갈 때 duplicate key 위반이 난다.
- 해결 패턴: delete 후 반드시 `flush()`를 호출해 삭제를 먼저 DB에 반영한 뒤 insert/save 해줘.
- 추가로 유니크 제약은 statement 단위로 검사되므로 order_num 스왑 같은 순서 재배치는 UPDATE 중간 상태에서도 충돌한다. 이때는 3단계 패턴: ① 삭제 대상 delete + flush ② 순서가 바뀌는 기존 row를 임시 음수 값으로 UPDATE + flush ③ 최종 값 저장.
- soft delete + 부분 유니크 인덱스(`WHERE deleted_at IS NULL`) 조합에서도 같은 문제가 난다. IDENTITY 전략은 신규 엔터티 `save()` 시 INSERT가 즉시 실행되는 반면 기존 row의 soft delete(UPDATE)는 flush까지 지연되므로, "기존 활성 row soft delete → 신규 insert" 재등록 로직은 soft delete 후 반드시 `flush()`를 호출하고 insert 해줘.

querydsl
- select 절은 `@QueryProjection` DTO 로 받아줘. Q 클래스는 kapt 가 생성한다 (`./gradlew kaptKotlin`).
- QueryDSL 조회 구현은 `repositoryimpl/XxxRepositorySupport` 에 `JPAQueryFactory` 를 주입받아 작성한다.

Native SQL / SQL injection 방어
- 조회는 QueryDSL을 우선하고, native query(`@Query(nativeQuery = true)`, `entityManager.createNativeQuery`)는 QueryDSL로 표현하기 어려운 경우(ON CONFLICT upsert, 대량 hard delete 등)에만 써줘.
- native query에 값은 반드시 파라미터 바인딩(`:name` + `setParameter`, `@Param`)으로 넣어줘. 문자열 보간·`joinToString`으로 SQL에 값을 직접 결합하지 마. `List<Long>`처럼 지금 타입상 안전해 보여도 시그니처가 바뀌면 바로 취약해지므로 예외 없이 바인딩해줘.
- `IN` 절도 Hibernate 컬렉션 파라미터(`IN (:ids)` + `setParameter("ids", list)`)를 써줘. 빈 리스트는 SQL 오류가 나므로 호출 전에 early return 해줘.
- SQL 문자열 보간이 허용되는 건 코드 상수인 테이블명·컬럼명·정렬 방향처럼 외부 입력이 절대 될 수 없는 식별자만이다. 요청 파라미터에서 온 값은 어떤 형태로도 보간하지 마.

서브쿼리 vs 조인
- 선택적 서브쿼리보다 선택적 조인 + where가 더 효율적이면 그렇게 해줘.
- 존재 여부로 필터만 할 때: `WHERE EXISTS` (부정 조건은 `NOT IN` 말고 반드시 `NOT EXISTS` — NULL 함정 방지).
- 대량 행에 다른 테이블 컬럼을 붙일 때: 조인. select 절 상관 스칼라 서브쿼리는 행마다 실행되므로 대량 조회에서 피해줘.
- 페이징된 소량 행에 값 몇 개 붙이는 정도는 스칼라 서브쿼리도 OK.
- 1:N 목록 붙이기(예: 글별 태그들)는 조인 fan-out을 피하려고 목록 먼저 뽑고 `IN ids` 2차 쿼리로 조회 후 메모리에서 조립하는 패턴을 써줘.

테스트 코드
- 단위 테스트는 `src/test` 에 kotest(`FunSpec`) + mockk 로 작성하고 Spring 컨텍스트를 띄우지 않는다. `./gradlew test` 로 돌고 CI(main.yml)도 이것만 돈다.
- `@SpringBootTest` 가 필요한 테스트(실제 DB)는 이름을 `*IntegrationTest` 로 끝내고 환경변수 게이트(`@EnabledIfEnvironmentVariable(named = "XXX_IT_ENABLED", matches = "true")`)를 걸어 개발자가 로컬에서만 돌린다. CI 러너에는 DB 가 없어 컨텍스트 로딩에서 실패한다.
- 테스트 데이터 생성 시 실제 사용자 전화번호나 무작위 전화번호를 넣지 마. 외부 발송(문자/알림)이 연결될 수 있으므로 비워두거나 발송 불가능한 명시적 테스트 값만 사용해줘.
- kotest `FunSpec` 은 기본 격리 모드(SingleInstance)라 스펙 본문에서 만든 mockk 객체가 테스트 간에 공유되어 호출 기록이 누적된다. `verify(exactly = ...)` 를 쓰는 스펙은 `beforeTest { clearMocks(mock1, mock2, ...) }` 로 테스트마다 기록과 스텁을 비우고, 각 테스트가 자기 스텁(`every`)을 다시 걸어줘. `mockkObject` 로 잡은 object 는 `afterTest { unmockkObject(...) }` 로 풀어줘.

로그
- `log.info("...")` 이런거 가급적 하지마 어차피 불필요해. CRUD 로그는 `ApiLoggingAspect` 가 관리해. throw 안하고 내용만 남기는 logger는 `DirectLogger` 를 활용해줘.

인덱스
1. 인덱스를 고려해야 할 컬럼
   - WHERE 조건에 자주 쓰이는 컬럼 (예: `WHERE member_id = ?`)
   - JOIN 조건에 쓰이는 컬럼 (예: `ON order.member_id = member.id`)
   - ORDER BY, GROUP BY에 자주 쓰이는 컬럼 (예: `ORDER BY created_at DESC`)
   - 카디널리티(값 다양성)가 높은 컬럼. status 같이 값이 2~3개뿐이면 효율이 낮고, email·user_id 처럼 거의 다 다른 값이면 효과적.
2. 인덱스를 피해야 할 컬럼
   - 업데이트가 잦은 컬럼 (인덱스도 같이 갱신되어 성능 저하)
   - 카디널리티가 낮은 컬럼 (gender, is_deleted)
   - 큰 TEXT, JSON 컬럼 (부분 검색용이라면 GIN 같은 특수 인덱스 고려)
3. 인덱스 전략
   - 단일 컬럼 인덱스: 자주 쓰이는 조건에 단순히 거는 방식.
   - 복합 인덱스: `WHERE member_id = ? AND status = ? AND created_at > ?` 이면 `(member_id, status, created_at)` 순서.
   - 커버링 인덱스: 인덱스만 보고도 결과를 낼 수 있는 경우. `SELECT id, created_at FROM orders WHERE member_id = ?` 이면 `(member_id, id, created_at)`.

비동기 컨슈머/외부 API 파이프라인 동시성·멱등성
- 메시지 컨슈머·비동기 파이프라인은 "메시지는 중복 발행될 수 있고(재발행 복구, 트리거 더블클릭 경쟁), 병렬 컨슈머가 같은 대상을 동시에 처리할 수 있다"를 전제로 짜줘.
- ① 처리 시작 시 상태 가드로 중복 메시지를 no-op 처리해줘.
- ② 재실행 경로에서 유니크 제약 대상을 지우고 다시 넣을 때는 delete 후 반드시 `flush()` (위 피벗테이블 flush 항목과 동일 원리 — IDENTITY INSERT 는 즉시, derived delete 는 커밋까지 지연).
- ③ 실패 마킹처럼 REQUIRES_NEW 별도 트랜잭션으로 남기는 기록은 경쟁 실행의 성공 결과를 덮어쓸 수 있다 — 기록 전에 현재 상태를 확인해줘.
- ④ 외부 API 호출은 DB 트랜잭션이 롤백돼도 실행된 채 남는다. 실패/재시도 경로에서 "외부는 실행됐는데 DB 는 롤백"인 정합 잔재가 어떻게 남는지 반드시 검토해줘. 커밋 뒤에 실행해야 하는 부수효과는 `runAfterTransactionCommit` 으로 감싸줘.
- ⑤ 어드민 버튼 같은 트리거 API 는 백엔드 상태 가드로 중복 실행을 막고, 프론트도 진행 중이면 버튼을 비활성화해줘.

Repository 네이밍 (순환참조 주의)
- JPA 인터페이스가 `XxxRepository`이고 같은 패키지 근처에 `@Component class XxxRepositoryImpl`이 있으면, Spring Data가 Impl 클래스를 custom fragment 구현체로 오인해 순환참조로 기동이 실패한다.
- 그래서 JPA 인터페이스는 `XxxJpaRepository`로 짓고(예: `SampleJpaRepository`), 이를 감싸는 `@Component` wrapper 가 `XxxRepositoryImpl`을 쓴다. QueryDSL 전용 클래스는 `XxxRepositorySupport` 로 짓는다. 새 repository 만들 때 이 충돌을 항상 피해줘.

규칙 파일 관리
- 도메인 지식이 늘어나면 이 파일에 이어붙이지 말고 `.cursor/rules/<도메인>.mdc` (alwaysApply: false, 설명 기반 자동 첨부) 를 새로 만들고, `.claude/rules/<도메인>.md` 도 같이 만들어줘 (`paths` 로 해당 소스 경로 지정).
- 소스 수정으로 이 문서 내용과 실제 코드가 달라지면(구조·경로·규칙 변경 등), 그 작업에서 이 md도 함께 업데이트해줘.
- 이 md를 수정하면 Cursor용 `.cursor/rules/clrew-api-rule.mdc` 도 같은 내용으로 맞춰줘.
