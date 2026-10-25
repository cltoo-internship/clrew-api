# clrew-api

clrew 백엔드 (Kotlin/Spring Boot). 아직 도메인·인증·외부 연동 없이
공통 응답/예외/파일 로깅/JPA·QueryDSL 골격만 있다 (스키마는 ddl-auto, 마이그레이션 도구 없음).

Cursor 규칙(`.cursor/rules/*.mdc`)을 Claude Code가 읽도록 `.claude/rules/*.md` 로 복사해 둔다.

- `paths` 없는 `.md` 는 세션마다 항상 로드된다 (Cursor `alwaysApply: true` 와 같음).
- `paths` 가 있는 규칙은 해당 소스 경로를 건드릴 때 로드된다.
- `.md` 와 `.mdc` 는 같은 내용이어야 한다. `.mdc`를 바꾸면 짝 `.md`를, `.md`를 바꾸면 짝 `.mdc`를 반드시 같이 수정한다.

작업 완료 후 컴파일/빌드는 사용자가 한다. 에이전트는 빌드하지 말고 빌드하라고만 안내한다.
