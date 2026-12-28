# Backend Structure

> 이 문서는 `tigerbox-server` 전용이다. `tigerbox-extractor`는 `extractor-structure.md`를 둔다.
> [development-conventions.md](development-conventions.md)와 [git-workflow.md](git-workflow.md)는 두 레포에 같은 내용으로 두지만, 이 문서는 레포마다 내용이 다르다.

## 1. 프로젝트 개요

TigerBox는 컨테이너 운송 오더를 한 곳에서 받아 검수·등록·회신하는 통합 인박스다.
신한 스퀘어브릿지 해커톤 4기 × 호랑이얼굴 과제로 앱SOL루트 팀이 개발한다.

| 레포                 | 역할                                                        | 스택                  |
| -------------------- | ----------------------------------------------------------- | --------------------- |
| `tigerbox-web`       | 실무자용 웹 화면 (통합 인박스, 오더 검수)                     | React, TypeScript, Vite |
| `tigerbox-server`    | 오더 관리 · 검수 · 등록 · 회신을 담당하는 메인 서버           | Spring Boot           |
| `tigerbox-extractor` | 원본 파일(메일, 엑셀, PDF)에서 오더 정보를 추출하는 서버      | FastAPI               |

### 연동 방향

```txt
tigerbox-web  ──(REST)──>  tigerbox-server  ──(REST)──>  tigerbox-extractor
                                  │
                                  └──(JDBC)──>  PostgreSQL
```

- 프론트는 `tigerbox-server`만 호출한다. `tigerbox-extractor`를 직접 호출하지 않는다.
- `tigerbox-server`가 원본 파일을 받아 `tigerbox-extractor`에 추출을 요청하고, 결과를 오더로 저장한다.
- 외부 연동 호출에는 반드시 타임아웃을 설정한다.

## 2. 패키지 구조

> **미정 — 프로젝트 초기화 PR에서 확정한다.**
>
> 현재 레포에는 Spring Boot 프로젝트가 아직 없다. 아래 항목을 정한 뒤 이 절을 채운다.
>
> - 베이스 패키지 이름 (예: `com.tigerbox.server`)
> - 계층 구조 방식 — 계층형(`controller` / `service` / `repository` / `domain`) vs 도메인형(`order` / `extraction` / `mail` 아래에 각 계층)
> - 공통 모듈 위치 (`global` 또는 `common`: 예외 처리, 설정, 응답 포맷)
> - DTO 네이밍과 위치 (`*Request` / `*Response`를 도메인별로 둘지 공통으로 둘지)
>
> 결정되면 디렉터리 트리와 각 계층의 책임, import 방향(상위 계층 → 하위 계층 단방향)을 여기에 적는다.

확정된 것:

- 클래스 접미사는 역할에 맞춰 통일한다: `*Controller`, `*Service`, `*Repository`, `*Request`, `*Response`, `*Exception`.
- Flyway 마이그레이션 위치: `src/main/resources/db/migration/`
- 네이밍 규칙은 [development-conventions.md의 Code Naming Convention](development-conventions.md#7-code-naming-convention)을 따른다.

## 3. 도메인 규칙

> **미정 — 도메인 설계 이슈에서 확정한다.**
>
> 아래를 정한 뒤 이 절을 채운다.
>
> - 오더 상태 머신 (수신 → 추출 → 검수 → 등록 → 회신의 실제 상태 이름과 전이 조건)
> - 오더 필수 항목과 검증 규칙 (컨테이너 번호 체크디지트, 날짜 보정 등)
> - 추출 신뢰도 처리 방식 (어느 수준부터 사람이 검수하는지)
> - 도메인 용어집 (`bl`, `eta`, `cntr` 등 축약어의 정식 의미)

## 4. 로컬 실행

> **미정 — 프로젝트 초기화 후 [README](../README.md)에 정리한다.**
>
> Java 버전, Gradle 실행 명령, Docker Compose(PostgreSQL), 필요한 환경 변수(`.env.example`)를 적는다.

## 5. 문서 구조

```txt
tigerbox-server
├── .github/
│   ├── pull_request_template.md
│   ├── ISSUE_TEMPLATE/issue.yml
│   └── workflows/ci.yml              # 미작성
├── docs/
│   ├── development-conventions.md    # 작업 종류, 커밋, PR, 이슈 (두 레포 같은 내용)
│   ├── git-workflow.md               # 브랜치, 머지, Flyway, 레포 설정 (두 레포 같은 내용)
│   └── backend-structure.md          # 이 문서 (레포마다 다름)
├── AGENTS.md                         # AI 코딩 도구용 안내 (어떤 문서를 언제 읽을지)
├── CLAUDE.md                         # AGENTS.md를 가리키는 한 줄
└── README.md                         # 소개, 로컬 실행, 검사 명령, 문서 링크
```

- PR·이슈 템플릿, `development-conventions.md`, `git-workflow.md`는 두 백엔드 레포에 **같은 내용**으로 둔다. 한쪽을 고치면 다른 쪽도 같이 고친다.
- 링크 대신 복사하는 이유: 각 레포에서 실행한 AI 코딩 도구가 다른 레포의 문서를 읽을 수 없기 때문이다.
- `ci.yml`, `AGENTS.md`, `*-structure.md`, `README.md`는 레포마다 내용이 다르다.
