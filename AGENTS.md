# TigerBox Server 작업 규칙

- 코드 작성이나 수정 전에 [개발 컨벤션](docs/development-conventions.md)을 읽고 적용한다.
- 파일을 추가하거나 옮기기 전에 [백엔드 구조](docs/backend-structure.md)를 읽고 파일 위치와 계층 방향을 확인한다. 구조가 "미정"으로 표시된 항목은 임의로 정하지 않고 사용자에게 묻는다.
- 브랜치 생성, 커밋, 푸시, PR 또는 병합 작업 전에 [Git 워크플로](docs/git-workflow.md)를 읽고 적용한다.
- PR 제목과 본문을 작성할 때 [개발 컨벤션](docs/development-conventions.md)의 PR 작성 규칙과 [PR 템플릿](.github/pull_request_template.md)을 따른다.
- 브랜치 변경, 커밋, 푸시, 병합은 사용자가 승인한 범위에서 진행한다.
- Flyway 마이그레이션을 추가하기 전에 [Git 워크플로의 Flyway 규칙](docs/git-workflow.md#7-flyway-migration-rules-server)을 읽는다. `develop`에 머지된 마이그레이션 파일은 수정하지 않는다.
- **이 레포는 public이다.** `.env`, API 키, 호랑이얼굴 제공 데이터를 커밋하지 않는다.
