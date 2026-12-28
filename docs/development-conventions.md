# Development Rules

> 이 문서는 `tigerbox-server`와 `tigerbox-extractor`에 **같은 내용으로** 둔다.
> 한쪽을 고치면 다른 쪽도 같은 시점에 고친다. 레포별로 다른 항목은 따로 표시했다.

## 1. General Principles

- 모든 코드 작성 및 수정 시 프로젝트 컨벤션을 준수한다.
- 기존 코드의 구조와 네이밍 일관성을 유지한다.
- 과도한 추상화보다 가독성과 유지보수성을 우선한다.
- 동일한 도메인 및 기능에는 일관된 용어를 사용한다.
- 컨벤션 변경이 필요한 경우 임의로 변경하지 않고 팀원과 논의한다.

## 2. Work Types

브랜치, 커밋, PR 제목, 이슈 제목, 라벨 모두 **아래 종류 하나로 통일**한다.

| Type       | Description                              | 비고                        |
| ---------- | ---------------------------------------- | --------------------------- |
| `feat`     | 신규 기능 개발 및 기존 기능 추가         |                             |
| `fix`      | 버그 및 오류 수정                        |                             |
| `refactor` | 기능 변경 없는 코드 구조 개선            |                             |
| `perf`     | 성능 개선                                |                             |
| `test`     | 테스트 코드 추가 및 수정                 |                             |
| `db`       | Flyway 마이그레이션 및 스키마 변경       | **server 전용** (extractor는 DB 없음) |
| `docs`     | 문서 작성 및 수정                        |                             |
| `chore`    | 개발 환경 설정, 패키지 관리 및 기타 작업 |                             |

- 프론트엔드(`tigerbox-web`)와 같은 목록에서 `style`(UI 스타일)을 빼고 `db`를 더한 구성이다.
- **기능 구현과 마이그레이션이 한 PR에 같이 있으면 `feat`를 쓴다.** `db`는 스키마 변경만 있는 PR에 쓴다.

## 3. Git Commit Convention

### Format

`{type}: {작업 내용}`

- Type은 영문 소문자로 작성한다.
- 작업 내용은 한글로 작성한다.
- 제목은 50자 이내로 쓰고 마침표를 찍지 않는다. (한글은 터미널에서 두 칸을 차지하므로 30자 안쪽을 권장한다.)
- "추가함"이 아니라 "추가"처럼 명사형으로 끝낸다.
- 하나의 커밋에는 하나의 작업 목적을 담는다. (Squash Merge되므로 필수는 아니지만 리뷰가 쉬워진다.)
- 이슈 번호를 제목에 쓰지 않는다. → [Pull Request Convention](#4-pull-request-convention)

### Examples

- `feat: 오더 엔티티와 상태 머신 추가`
- `fix: 월 누락 날짜 추정 오류 수정`
- `refactor: extractor 클라이언트 분리`
- `perf: 오더 목록 조회 쿼리 개선`
- `test: 컨테이너 번호 체크디지트 테스트 추가`
- `db: 오더 테이블 마이그레이션 추가`
- `docs: API 계약 문서 추가`
- `chore: Docker Compose에 PostgreSQL 추가`

## 4. Pull Request Convention

### Title

커밋 메시지와 **동일한 형식**을 사용한다.

`{type}: {작업 내용}`

> Squash Merge를 하면 **PR 제목이 그대로 `develop`의 커밋 메시지**가 되고, GitHub이 끝에 PR 번호를 자동으로 붙인다.
> (예: `feat: 메일 수신 IMAP 연동 (#15)`)
> 그래서 PR 제목은 커밋 컨벤션을 지키고, 번호가 두 번 붙지 않도록 이슈 번호를 넣지 않는다.

### Body

[PR 템플릿](../.github/pull_request_template.md)을 따른다. 다음 항목을 포함한다.

- 작업 내용
- 관련 이슈 (`Closes #이슈번호`) — **이슈 번호를 직접 쓰는 곳은 여기 하나뿐이며 필수**
- 변경 사항 체크 (API 변경, DB 마이그레이션, 테스트)
- 스크린샷 (선택) — API 응답, Swagger, 추출 결과 JSON 등
- 리뷰 요청 사항

### Rules

- 하나의 PR에는 하나의 작업 목적을 담는다.
- PR 생성 전 담당 기능의 정상 동작과 검사 명령 통과 여부를 확인한다.
- 변경은 **400줄 이내를 권장**한다. 단 프로젝트 초기 세팅과 자동 생성 코드는 예외로 둔다.
- API 계약(Spring ↔ FastAPI, 프론트 연동 API)이 바뀌면 **API 문서를 함께 갱신**한다.
- 코드 리뷰 승인 및 충돌 해결 후 Merge한다.

### Merge Conditions

- 리뷰 승인 **1명 이상**
- CI 통과
  - 공통: PR 제목 형식 검사 (`main`으로 가는 PR은 제외)
  - server: 빌드 + 테스트 + Spotless 검사 + Flyway 버전 중복 검사
  - extractor: `ruff check .` + `ruff format --check .` + pytest (mypy는 익숙해지면 추가)

머지 방식과 브랜치 전략은 [git-workflow.md](git-workflow.md)를 따른다.

## 5. Code Review

- 백엔드 2명은 **상대방 PR을 서로 리뷰**한다 (레포와 상관없이).
- 프론트 연동 API가 바뀌는 PR은 **프론트 1명에게 공유**한다.
- 리뷰 요청 전 작성한 코드를 자체 검토한다.
- 리뷰는 요청 후 **반나절 안에** 한다.
- 가독성, 유지보수성, 오류 가능성을 중점적으로 검토한다.
- 수정 요청 시 이유와 개선 방향을 함께 전달한다.
- 개인적인 스타일보다 프로젝트 컨벤션을 우선한다.
- 필수 수정 사항과 단순 개선 제안을 구분한다.
- 의견 차이는 상호 논의를 통해 해결한다.

## 6. Issue Convention

- 제목: `[{type}] 할 일` — 예) `[feat] 오더 엔티티 설계`, `[fix] 날짜 연도 보정 오류`, `[db] 오더 테이블 생성`
- 종류는 [Work Types](#2-work-types)와 동일하다.
- 라벨: 제목의 종류와 **같은 라벨**을 붙인다. (server 8개, extractor 7개 — `db` 제외)
- 담당자(Assignee)와 Projects 보드 상태(Todo → In Progress → Review → Done)를 지정한다.
- Organization Projects 보드에서는 **Repository 열**을 켜서 server와 extractor를 구분한다.
- 하나의 이슈 = 하나의 브랜치 = 하나의 PR을 기준으로 한다.
- 이슈 템플릿: [`.github/ISSUE_TEMPLATE/issue.yml`](../.github/ISSUE_TEMPLATE/issue.yml)
- 버그가 많아지면 버그용 템플릿(재현 방법, 기대 결과, 실제 결과)을 추가한다.

> 이슈·라벨·Projects 보드는 **백엔드 2개 레포에서만** 운영한다. 프론트엔드(`tigerbox-web`)는 PR 중심으로 운영한다.

## 7. Code Naming Convention

| Target                 | Convention       | Example                |
| ---------------------- | ---------------- | ---------------------- |
| Package                | 소문자 (단어 구분 없음) | `com.tigerbox.order`   |
| Class / Interface      | PascalCase       | `OrderService`         |
| Enum                   | PascalCase       | `OrderStatus`          |
| Enum Constant          | UPPER_SNAKE_CASE | `PENDING_REVIEW`       |
| Method                 | camelCase        | `findOrderById`        |
| Variable               | camelCase        | `orderList`            |
| Constant               | UPPER_SNAKE_CASE | `MAX_FILE_SIZE`        |
| Boolean                | is / has / can 접두 | `isReviewed`           |
| Test Method            | camelCase 또는 한글  | `오더_상태_전이_실패`         |
| DB Table / Column      | snake_case       | `order_item`           |
| Flyway Migration       | `V{번호}__{설명}.sql` | `V3__create_order_table.sql` |
| JSON 필드 (API 응답)       | camelCase        | `containerNo`          |

### Rules

- 클래스 접미사는 역할에 맞춰 통일한다: `*Controller`, `*Service`, `*Repository`, `*Request`, `*Response`, `*Exception`.
- 메서드명은 동작을 나타내는 동사로 시작한다.
- 의미를 파악하기 어려운 축약어를 지양한다. 단 도메인 용어(`bl`, `eta`, `cntr`)는 팀 용어집을 따른다.
- 한 도메인 개념에는 한 가지 이름만 쓴다. (`order` / `job` / `task` 혼용 금지)

## 8. Code Quality

- 사용하지 않는 변수, 메서드, import를 제거한다.
- 중복 로직은 필요에 따라 공통 메서드 또는 클래스로 분리한다.
- 의미를 파악하기 어려운 하드코딩 값은 상수로 관리한다.
- 불필요한 주석 및 디버깅용 출력을 제거한다. 로깅은 로거를 사용한다.
- 복잡한 비즈니스 로직은 작성 의도와 이유를 주석으로 남긴다.
- 과도한 추상화를 지양한다. 구현체가 하나뿐인 인터페이스를 습관적으로 만들지 않는다.
- 예외는 삼키지 않는다. 처리하지 않을 거라면 그대로 던진다.
- 외부 연동(extractor 호출, 메일 수신)에는 타임아웃을 설정한다.

## 9. Formatting and Linting

| 레포                 | 도구                                | 자동 정리                      | CI 검사                           |
| -------------------- | ----------------------------------- | ------------------------------ | --------------------------------- |
| `tigerbox-server`    | Spotless (Google Java Format)       | `./gradlew spotlessApply`      | `./gradlew spotlessCheck`         |
| `tigerbox-extractor` | ruff (린트 + 포맷), mypy (선택)      | `ruff check . && ruff format .`| `ruff format --check .`, `mypy .` |

### Rules

- 프로젝트에 설정된 포맷터 설정을 준수한다.
- 저장 시 자동 포맷팅 적용을 권장한다.
- 개인적인 포맷팅 설정으로 인한 불필요한 변경을 지양한다.
- PR 생성 전 포맷 검사와 빌드·테스트 통과 여부를 확인한다.

## 10. Environment Variables and Security

> **세 레포 모두 public이다.** 한 번 커밋된 내용은 되돌려도 Git 이력과 GitHub 캐시에 남는다.

- API Key, 비밀번호, DB 접속 정보를 소스 코드에 하드코딩하지 않는다.
- `.env`와 `application-local.yml` 등 민감한 정보가 담긴 파일을 Git에 등록하지 않는다. ([`.gitignore`](../.gitignore)에 등록되어 있다)
- 필요한 환경 변수 항목은 `.env.example`로 공유한다. 값은 비워 둔다.
- **호랑이얼굴 제공 데이터, 실제 기업 데이터, 개인정보가 포함된 파일을 커밋하지 않는다.** 원본 파일은 `data/` 또는 `samples/` 안에만 둔다. (두 디렉터리는 통째로 ignore되어 있다)
- 테스트 픽스처와 문서 예시에는 실데이터 대신 가공한 값을 쓴다.
- 키가 커밋된 것을 발견하면 **되돌리기 전에 먼저 해당 키를 폐기·재발급**한다.

## 11. Dependency Management

- 빌드 도구는 Gradle을 사용한다 (server). extractor는 팀에서 정한 Python 패키지 관리자를 사용한다.
- 새로운 라이브러리 도입 시 사용 목적과 필요성을 팀원에게 공유한다.
- 동일한 역할을 수행하는 라이브러리의 중복 설치를 지양한다.
- 락 파일을 Git에 포함하여 관리한다.
- 팀에서 지정한 Java 및 Python 버전을 사용한다.

## 12. AI Agent Behavior

- 사용자가 요청한 작업 범위 내에서 코드를 수정한다.
- 기존 코드와 프로젝트 설정을 먼저 확인한다.
- 확정되지 않은 요구사항이나 비즈니스 규칙을 임의로 생성하지 않는다.
- 컨벤션 및 프로젝트 설정을 임의로 변경하지 않는다.
- 새로운 라이브러리가 필요한 경우 도입 이유를 설명한다.
- 관련 없는 파일이나 기능을 불필요하게 수정하지 않는다.
- 실행하지 않은 테스트나 검증 작업을 완료했다고 보고하지 않는다.
- 작업 완료 후 주요 변경 사항과 검증 결과를 전달한다.
- 명시적인 요청 없이 Commit, Push, Merge를 수행하지 않는다.

Git 작업에 대한 추가 규칙은 [git-workflow.md](git-workflow.md)의 AI Agent Behavior를 따른다.
