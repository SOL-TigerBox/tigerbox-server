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

베이스 패키지는 `com.tigerbox.server`. **도메인형**으로 둔다 — 도메인별로 묶고 그 안에 계층을 둔다.

```txt
com.tigerbox.server
├── TigerboxServerApplication.java
├── order/              오더 등록·검수·상태 전이·회신
│   ├── controller/
│   ├── service/
│   ├── repository/
│   ├── domain/
│   └── dto/
├── extraction/         원본 파일에서 오더 정보 추출 (extractor 서버 호출)
│   ├── service/
│   ├── client/
│   └── dto/
├── mail/               오더 메일 수신·회신
│   ├── service/
│   └── dto/
└── global/             도메인에 속하지 않는 공통 코드
    ├── config/
    ├── exception/
    └── response/
```

계층형 대신 도메인형을 고른 이유는 **백엔드 2명이 서로 다른 도메인을 맡으면 같은 파일을 건드릴 일이 거의 없어서**다. 계층형은 두 명이 `controller/`, `service/`를 동시에 건드리게 된다.

각 도메인 폴더에는 그 패키지가 무엇을 담는지 적은 `package-info.java`가 있다. 하위 계층 폴더는 실제 클래스가 생길 때 만든다.

### 계층 책임과 import 방향

```txt
controller → service → repository → domain
                ↓
              client (외부 서버 호출)
```

- `controller` — HTTP 요청/응답만 다룬다. 비즈니스 로직을 두지 않는다.
- `service` — 비즈니스 로직과 트랜잭션 경계.
- `repository` — DB 접근.
- `domain` — 엔티티와 도메인 규칙.
- `client` — 외부 서버 호출. **반드시 타임아웃을 설정한다.**
- `dto` — 요청/응답 객체. 도메인별로 둔다. 엔티티를 그대로 노출하지 않는다.

**import는 위 방향으로만 흐른다.** `repository`가 `service`를 부르거나 `domain`이 `controller`를 아는 일은 없다.

도메인 간 호출이 필요하면 `service` 레벨에서 한다. 다른 도메인의 `repository`를 직접 부르지 않는다.

### 확정된 것

- 클래스 접미사는 역할에 맞춰 통일한다: `*Controller`, `*Service`, `*Repository`, `*Request`, `*Response`, `*Exception`.
- Flyway 마이그레이션 위치: `src/main/resources/db/migration/`
- 네이밍 규칙은 [development-conventions.md의 Code Naming Convention](development-conventions.md#7-code-naming-convention)을 따른다.

### 아직 비어 있는 것

`global/exception`과 `global/response`는 패키지만 있고 구현이 없다. 응답 포맷과 예외 처리 방식은 **프론트엔드와 합의할 API 계약**이라 백엔드가 단독으로 정하지 않는다.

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

절차와 명령은 [README](../README.md)에 있다. 구조상 알아둘 점만 여기 적는다.

- **Java 21.** `build.gradle`의 toolchain이 21로 고정돼 있어, 다른 버전의 JDK를 쓰더라도 Gradle이 21을 찾아 쓴다. 없으면 자동으로 내려받는다(`settings.gradle`의 foojay-resolver).
- **DB 접속 정보는 `application.yml`의 기본값**이 로컬 Docker DB를 가리킨다. 설정 파일을 복사하는 단계가 없다. 배포 환경에서는 `DB_URL`·`DB_USERNAME`·`DB_PASSWORD` 환경변수로 덮어쓴다.
- **포트는 5433.** 로컬에 이미 PostgreSQL이 떠 있는 경우가 흔해 기본 포트를 비켜 뒀다. 호스트 5433 → 컨테이너 5432로 매핑한다.
- **`.env`는 Docker Compose 전용이다.** Spring Boot는 `.env`를 읽지 않는다.
- **스키마의 주인은 Flyway다.** `ddl-auto: validate`라서 Hibernate는 검증만 한다. 엔티티를 추가하면 대응하는 마이그레이션도 함께 추가해야 기동된다.

## 5. 문서 구조

```txt
tigerbox-server
├── .github/
│   ├── pull_request_template.md
│   ├── ISSUE_TEMPLATE/issue.yml
│   └── workflows/ci.yml              # 빌드·테스트·포맷, Flyway 번호, PR 제목 검사
├── docs/
│   ├── development-conventions.md    # 작업 종류, 커밋, PR, 이슈 (두 레포 같은 내용)
│   ├── git-workflow.md               # 브랜치, 머지, Flyway, 레포 설정 (두 레포 같은 내용)
│   └── backend-structure.md          # 이 문서 (레포마다 다름)
├── src/main/java/com/tigerbox/server/ # 2장 참고
├── src/main/resources/
│   ├── application.yml
│   └── db/migration/                 # Flyway 마이그레이션 (아직 없음)
├── build.gradle                      # Java 21, Spring Boot, Spotless
├── settings.gradle                   # toolchain 자동 프로비저닝
├── gradlew / gradle/wrapper/         # Gradle 9.9.4 (생성 파일, 커밋함)
├── docker-compose.yml                # PostgreSQL 18
├── .env.example                      # Docker Compose 전용 값
├── AGENTS.md                         # AI 코딩 도구용 안내 (어떤 문서를 언제 읽을지)
├── CLAUDE.md                         # AGENTS.md를 가리키는 한 줄
└── README.md                         # 소개, 로컬 실행, 검사 명령, 문서 링크
```

`src/test/`는 아직 없다. 첫 테스트가 생기는 도메인 PR에서 추가하며, 그때 테스트가 DB를 어떻게 확보할지 정한다(Testcontainers, CI 서비스 컨테이너, 슬라이스 테스트).

- PR·이슈 템플릿, `development-conventions.md`, `git-workflow.md`는 두 백엔드 레포에 **같은 내용**으로 둔다. 한쪽을 고치면 다른 쪽도 같이 고친다.
- 링크 대신 복사하는 이유: 각 레포에서 실행한 AI 코딩 도구가 다른 레포의 문서를 읽을 수 없기 때문이다.
- `ci.yml`, `AGENTS.md`, `*-structure.md`, `README.md`는 레포마다 내용이 다르다.
