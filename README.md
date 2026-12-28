# tigerbox-server

신한 스퀘어브릿지 해커톤 4기 × 호랑이얼굴 | 컨테이너 운송 오더 통합 인박스 - Spring Boot 백엔드

오더 관리·검수·등록·회신을 담당하는 메인 서버입니다. 원본 파일에서 오더 정보를 추출하는 작업은 [`tigerbox-extractor`](https://github.com/SOL-TigerBox/tigerbox-extractor)(FastAPI)가 맡고, 웹 화면은 [`tigerbox-web`](https://github.com/SOL-TigerBox/tigerbox-web)(React)입니다.

## 로컬에서 실행

> Spring Boot 프로젝트 초기화 후 작성합니다. Java 버전, Gradle 실행 명령, Docker Compose(PostgreSQL), 필요한 환경 변수를 정리할 예정입니다.

## 코드 검사

> 프로젝트 초기화 후 작성합니다. 예정 항목은 아래와 같습니다.

| 명령                       | 동작                          |
| -------------------------- | ----------------------------- |
| `./gradlew spotlessApply`  | 코드 포맷 자동 정리           |
| `./gradlew spotlessCheck`  | 코드 포맷 검사 (CI)           |
| `./gradlew build`          | 빌드 및 테스트                |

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
