# Git Branch Rules

> 이 문서는 `tigerbox-server`와 `tigerbox-extractor`에 **같은 내용으로** 둔다.
> 한쪽을 고치면 다른 쪽도 같은 시점에 고친다. 레포별로 다른 항목은 따로 표시했다.

## 1. Branch Strategy

```txt
main       배포 · 시연용 (직접 Push 금지)
develop    개발 통합용 (기본 브랜치, PR로만 Merge)
{type}/{작업명}   작업 브랜치 (develop에서 생성하여 develop으로 PR)
```

- `develop`을 기본 브랜치로 두고, 모든 작업 브랜치는 최신 `develop`에서 생성한다.
- `main`은 시연·배포 시점의 상태를 고정해 둔다.
- `release`, `hotfix` 브랜치는 운영하지 않는다. (마지막 주 기능 동결로 대응한다)

> 프론트엔드(`tigerbox-web`)는 `develop` 없이 `main` 중심의 GitHub Flow를 쓴다.
> 백엔드만 `develop`을 두는 이유는 **Flyway 마이그레이션이 공용 DB에서 되돌리기 어렵고, 시연용 `main`을 고정해 둘 필요가 있기 때문**이다.

## 2. Branch Naming Convention

### Format

`{type}/{작업명}`

- 영문 **소문자, 숫자, 하이픈(`-`)만** 사용한다. 한글, 공백, 언더스코어는 쓰지 않는다.
- 단어 사이는 하이픈으로 구분한다.
- 작업 목적을 명확하게 파악할 수 있도록 작성한다.
- 하나의 브랜치에는 하나의 작업 목적(= 하나의 이슈)을 담는다.
- **이슈 번호를 붙이지 않는다.**
- 기존 브랜치와 이름이 겹치면 설명을 조금 더 붙인다. 예) `fix/date-parse` → `fix/date-parse-month`

Type은 [development-conventions.md의 Work Types](development-conventions.md#2-work-types)와 동일하다.

### Examples

- `feat/order-entity`
- `feat/email-integration`
- `fix/date-parse`
- `refactor/extractor-client`
- `perf/order-query`
- `test/container-checkdigit`
- `db/order-table`
- `docs/api-contract`
- `chore/docker-compose`

❌ `Feat/Order` (대문자) ❌ `feat/오더-엔티티` (한글) ❌ `feat/order_entity` (언더스코어) ❌ `feat/15-order` (이슈 번호)

> 브랜치 이름은 CI로 검사하지 않는다. 머지 후 바로 삭제되고 이력에 남지 않기 때문이다. PR 제목만 검사한다.

## 3. Branch Workflow

1. GitHub 이슈를 생성하고 Projects 보드에 연결한다.
2. `git pull`로 `develop`을 최신화한다.
3. `develop`에서 작업 브랜치를 생성한다. (한 브랜치 = 한 이슈)
4. 담당 기능을 개발하고 자체 테스트를 진행한다.
5. 작업 내용을 Commit 및 Push한다.
6. `develop`을 대상으로 PR을 생성한다. 본문에 `Closes #이슈번호`를 쓴다.
7. 코드 리뷰를 진행하고 필요한 수정 사항을 반영한다.
8. 리뷰 승인 1명 + CI 통과 후 **Squash and merge**한다.
9. 머지된 작업 브랜치를 삭제한다. (이슈는 자동으로 닫히고 보드에서 Done으로 이동한다)
10. 시연·배포 시점에 `develop` → `main` PR을 생성하고 **Create a merge commit**으로 머지한다.

```bash
# 작업 시작
git switch develop
git pull
git switch -c feat/order-entity

# 작업 후
git push -u origin feat/order-entity
```

## 4. Branch Management

- `main`과 `develop`에 직접 Push하지 않는다.
- 모든 작업은 별도의 작업 브랜치에서 진행한다.
- 현재 작업과 관련 없는 변경 사항을 동일한 브랜치에 포함하지 않는다.
- 새로운 작업 브랜치를 생성하기 전 최신 `develop`을 반영한다.
- 모든 코드는 PR을 통해 병합한다.
- PR은 최소 1명 이상의 코드 리뷰 및 승인을 받은 후 병합한다.
- 병합 전 코드 충돌 및 빌드 오류 여부를 확인한다.
- 병합이 완료된 작업 브랜치는 삭제한다.

## 5. Merge Strategy

| PR 방향              | 방식                      | 이유                                                    |
| -------------------- | ------------------------- | ------------------------------------------------------- |
| 작업 브랜치 → `develop` | **Squash and merge** (항상) | 작업 단위로 이력을 관리한다. PR 제목이 커밋 메시지가 된다. |
| `develop` → `main`   | **Create a merge commit** | Squash하면 `main`과 `develop` 이력이 어긋나 다음 머지 때 충돌한다. |

- Squash Merge 시 커밋 메시지는 [커밋 컨벤션](development-conventions.md#3-git-commit-convention)을 준수한다.
- `develop` → `main` PR은 **PR 제목 형식 검사에서 제외**한다. (빌드·테스트는 그대로 실행한다)
  - 제목은 자유롭게 쓴다. 예) `develop → main: 쇼케이스 배포`
- 코드 리뷰 승인 및 충돌 해결이 완료되지 않은 PR은 병합하지 않는다.

## 6. Conflict Resolution

- 코드 충돌은 해당 작업 브랜치에서 해결한다.
- 다른 팀원의 작업 내용과 충돌하는 경우 해당 팀원과 소통한 후 수정한다.
- 기존 코드의 변경 의도를 파악하지 않은 상태에서 임의로 충돌을 해결하지 않는다.
- 충돌 해결 후 정상 동작 여부를 확인한다.
- 충돌이 해결되지 않은 상태에서는 병합하지 않는다.

## 7. Flyway Migration Rules (server)

- 파일 이름: `V{번호}__{설명}.sql` — 예) `V3__create_order_table.sql`
- 위치: `src/main/resources/db/migration/`
- 설명은 영문 소문자와 언더스코어로 쓴다. 번호와 설명 사이는 **언더스코어 두 개**다.

### 번호 충돌과 순서

백엔드 2명이 동시에 마이그레이션을 만들면 번호가 겹칠 수 있다. CI가 **번호 중복**은 잡아 주지만 **머지 순서**는 잡지 못한다.

> 둘이 각각 `V3`, `V4`를 만들었는데 `V4` PR이 먼저 머지되면, 나중에 들어온 `V3`는 이미 `V4`가 적용된 DB에서 실패한다.
> Flyway 기본값이 `outOfOrder=false`이기 때문이다.

그래서 다음 규칙을 지킨다.

- PR을 올리기 전 `develop`을 최신으로 받고 **번호가 비어 있는지 확인**한다.
- 내 PR보다 **뒤 번호가 먼저 머지됐으면, 내 마이그레이션 번호를 뒤로 밀어 다시 만든다.** 로컬 DB를 초기화하고 다시 실행한다.
- 이미 `develop`에 머지된 마이그레이션 파일은 **수정하지 않고** 새 번호로 추가한다.
  - 예외: `develop`에 머지되기 전 **내 브랜치에만 있는 마이그레이션 파일은 수정해도 된다.**
- 번호 충돌이 잦아지면 타임스탬프 방식(`V20261228_1430__create_order_table.sql`)으로 바꾸는 것을 논의한다.

## 8. Repository Settings

레포 설정은 아래 상태를 유지한다. (설정 변경은 레포 관리자가 한다)

**Merge 설정**

- [x] Allow squash merging — 켜기
- [x] Allow merge commits — 켜기
- [ ] Allow rebase merging — **끄기**
- [x] Automatically delete head branches — 켜기

**브랜치 보호 (`main`, `develop`)**

- [x] Require a pull request before merging
- [x] Require approvals — 1명
- [x] Require status checks to pass — **CI를 만든 뒤 해당 검사를 등록해야 실제로 막힌다**
- [ ] Do not allow bypassing the above settings — **끄기**
  - 백엔드가 2명이라 상대방이 유일한 리뷰어다. 시연 당일 리뷰어가 없을 때 관리자가 뚫을 수 있어야 한다.
  - 평소에는 규칙대로 PR·리뷰를 거친다. 우회는 최후 수단이다.
- [ ] Allow force pushes — 끄기
- [ ] Allow deletions — 끄기

## 9. AI Agent Behavior

- 작업 시작 전 현재 브랜치 및 작업 트리 상태를 확인한다.
- 사용자가 요청한 작업 범위 내에서 변경 사항을 관리한다.
- 브랜치 생성 시 이 문서의 브랜치 네이밍 컨벤션을 준수한다.
- 커밋 및 PR 작성 시 [개발 컨벤션](development-conventions.md)을 준수한다.
- 명시적인 요청 없이 브랜치를 생성, 전환 또는 삭제하지 않는다.
- 명시적인 요청 없이 Commit, Push, PR 생성, Merge를 수행하지 않는다.
- 사용자의 기존 변경 사항을 임의로 삭제하거나 덮어쓰지 않는다.
- Force Push, Hard Reset 등 기존 작업 이력을 손상시킬 수 있는 명령을 임의로 실행하지 않는다.
- 코드 충돌 발생 시 임의로 기존 코드를 제거하지 않고 사용자에게 상황을 전달한다.
- Git 작업 수행 후 변경 사항 및 작업 결과를 전달한다.
- 실행하지 않은 Git 작업이나 검증(빌드·테스트)을 완료했다고 보고하지 않는다.
- **`develop`에 머지된 Flyway 마이그레이션 파일을 수정하지 않는다.**
- **`.env`, API 키, 호랑이얼굴 제공 데이터를 커밋하지 않는다.** 세 레포 모두 public이다.
