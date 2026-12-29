# tigerbox-server

신한 스퀘어브릿지 해커톤 4기 × 호랑이얼굴 | 컨테이너 운송 오더 통합 인박스 - Spring Boot 백엔드

오더 관리·검수·등록·회신을 담당하는 메인 서버입니다. 원본 파일에서 오더 정보를 추출하는 작업은 [`tigerbox-extractor`](https://github.com/SOL-TigerBox/tigerbox-extractor)(FastAPI)가 맡고, 웹 화면은 [`tigerbox-web`](https://github.com/SOL-TigerBox/tigerbox-web)(React)입니다.

## 로컬에서 실행

Java 21과 Docker가 필요합니다. Gradle은 설치하지 않아도 됩니다 (wrapper 사용).

```bash
git clone https://github.com/SOL-TigerBox/tigerbox-server.git
cd tigerbox-server

docker compose up -d      # PostgreSQL 18 (호스트 5433)
./gradlew bootRun         # http://localhost:8080
```

설정 파일을 복사하는 단계는 없습니다. `application.yml`의 기본값이 위 Docker DB를 가리킵니다.

JDK가 21이 아니어도 됩니다. Gradle이 21을 찾아 쓰고, 없으면 자동으로 내려받습니다.

### 알아둘 점

- **DB 포트는 5433입니다.** 로컬에 이미 PostgreSQL이 떠 있는 경우가 흔해 기본 포트를 비켜 뒀습니다. 바꾸려면 `.env`에 `DB_PORT`를 설정하고 `DB_URL`도 함께 맞춰 주세요.
- **DB는 `127.0.0.1`에만 열려 있습니다.** 기본 비밀번호를 쓰기 때문에 같은 네트워크의 다른 기기에서 접속되지 않도록 묶어 뒀습니다. 같은 머신의 DB 도구(DBeaver, psql)는 그대로 됩니다.
- **`.env`는 Docker Compose 전용입니다.** Spring Boot는 `.env`를 읽지 않습니다. 애플리케이션 설정을 바꾸려면 셸 환경변수(`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`)를 쓰거나 `application.yml`을 고칩니다. 값 참고용으로 [`.env.example`](.env.example)을 두었습니다.
- **스키마는 Flyway가 관리합니다.** `ddl-auto: validate`라서 엔티티만 추가하고 마이그레이션을 빠뜨리면 기동 시 실패합니다.
- **IntelliJ에서 Lombok을 쓰려면** Lombok 플러그인을 설치하고 `Settings → Build, Execution, Deployment → Compiler → Annotation Processors`에서 `Enable annotation processing`을 켜야 합니다.

### DB 초기화

```bash
docker compose down -v    # 볼륨까지 삭제
docker compose up -d
```

머지되지 않은 내 브랜치의 마이그레이션을 고쳤을 때 이렇게 되돌립니다. 자세한 규칙은 [Git 워크플로의 Flyway 규칙](docs/git-workflow.md#7-flyway-migration-rules-server)을 참고하세요.

## 코드 검사

```bash
./gradlew spotlessApply   # 코드 포맷 자동 정리
./gradlew spotlessCheck   # 코드 포맷 검사
./gradlew build           # 빌드 (포맷 검사 포함)
```

`spotlessCheck`와 `build`는 **DB가 없어도 돌아갑니다.** 아직 테스트가 없어서입니다. PR 전에 `./gradlew spotlessApply`와 `./gradlew build`를 돌려 주세요.

포맷터는 Google Java Format입니다. 들여쓰기 2칸은 포맷터 고정값이라 개인 IDE 설정과 어긋날 수 있는데, `spotlessApply`로 맞추면 됩니다. 한글은 1칸으로 계산하므로 터미널에서 보기보다 긴 줄이 통과할 수 있습니다.

## 문서

| 문서                                                         | 내용                                              |
| ------------------------------------------------------------ | ------------------------------------------------- |
| [개발 컨벤션](docs/development-conventions.md)                 | 작업 종류, 커밋·PR·이슈 규칙, 네이밍, 보안         |
| [Git 워크플로](docs/git-workflow.md)                           | 브랜치 전략, 머지 방식, Flyway 규칙, 레포 설정     |
| [백엔드 구조](docs/backend-structure.md)                       | 프로젝트 개요, 패키지 구조, 도메인 규칙            |
| [AGENTS.md](AGENTS.md)                                         | AI 코딩 도구용 안내                                |

`development-conventions.md`와 `git-workflow.md`는 `tigerbox-extractor`와 **같은 내용**으로 둡니다. 한쪽을 고치면 다른 쪽도 같이 고쳐 주세요.

## 팀 작업 방식

최신 `develop`에서 작업 브랜치를 만들고, 검증을 마친 뒤 `develop`으로 PR을 엽니다. PR은 팀원 1명 이상의 승인과 CI 통과 후 **Squash Merge**합니다. 시연·배포 시점에 `develop` → `main` PR을 **Merge commit**으로 병합합니다.

자세한 내용은 [Git 워크플로](docs/git-workflow.md)를 참고하세요.
