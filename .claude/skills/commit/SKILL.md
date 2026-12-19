---
name: commit
description: 현재 변경 사항을 AngularJS Commit Conventions에 맞는 메시지로 커밋한다. 사용자가 "커밋해줘", "커밋 메시지 만들어줘", "/commit", "/commit feat 쿠폰 적용" 등으로 요청할 때 사용한다.
---

# AngularJS Commit Conventions 커밋

현재 작업 트리의 변경 사항을 AngularJS Commit Conventions 형식의 메시지로 커밋한다.

## 진행 순서

1. `git status`와 `git diff`(staged가 있으면 `git diff --cached`)로 변경 내용을 파악한다.
2. staged 파일이 없으면 변경된 파일을 확인하고, 논리적으로 하나의 커밋 단위인지 판단한다.
   - 서로 다른 성격의 변경이 섞여 있으면(예: 기능 추가 + 테스트 + 무관한 설정 변경) 분리 커밋을 제안한다.
3. 변경 내용에 맞는 type/scope/subject를 정해 커밋 메시지를 작성한다.
4. `git commit`을 실행한다. staged 파일이 없으면 관련 파일만 `git add` 후 커밋한다.

## 커밋 메시지 형식

```
<type>(<scope>): <subject>

<body>

<footer>
```

- 제목 줄(첫 줄)은 70자 이내로 작성한다.
- body와 footer는 선택 사항이며, 각 줄은 100자를 넘지 않는다.
- 제목과 body, body와 footer 사이에는 빈 줄을 넣는다.

### type (필수)

| type | 용도 |
|---|---|
| feat | 새로운 기능 추가 |
| fix | 버그 수정 |
| docs | 문서만 변경 |
| style | 코드 의미에 영향 없는 포맷팅, 세미콜론 누락 등 |
| refactor | 기능 변경 없는 코드 구조 개선 |
| test | 테스트 추가·수정 (프로덕션 코드 변경 없음) |
| chore | 빌드, 보조 도구, 설정 등 유지보수 작업 |

### scope (선택)

변경이 영향을 주는 영역을 소문자로 적는다. 예: `order`, `coupon`, `member`. 영역을 특정하기 어려우면 생략한다.

### subject (필수)

- 명령형 현재 시제로 작성한다 (영어라면 "add", "change" — "added", "changes" 금지).
- 첫 글자를 대문자로 쓰지 않는다 (한글이면 무관).
- 마침표로 끝내지 않는다.
- 이 저장소는 한국어 커밋 메시지를 사용하므로 subject는 한국어로 작성한다 (예: `feat(coupon): 무료 배송 쿠폰 적용 기능 추가`).

### body (선택)

- 무엇을, 왜 변경했는지를 설명한다 (어떻게는 코드가 보여준다).
- 명령형 현재 시제를 유지한다.
- 이전 동작과의 차이를 설명할 가치가 있을 때만 작성한다.

### footer (선택)

- **Breaking Changes**: `BREAKING CHANGE:` 로 시작해 변경 내용, 마이그레이션 방법을 적는다.
- **이슈 참조**: `Closes #123`, `Fixes #123` 형식으로 적는다. 여러 개면 `Closes #123, #245`.

## 규칙

- 사용자가 type이나 메시지를 지정하면 그대로 따르되, 형식(70자 제한, 명령형 등)에 어긋나면 맞게 다듬고 알려준다.
- 하나의 커밋에는 하나의 논리적 변경만 담는다.
- `git push`는 사용자가 요청하지 않는 한 하지 않는다.
- 커밋 후 `git log -1 --stat`으로 결과를 보여준다.

## 좋은 예시

```
feat(coupon): 무료 배송 쿠폰 적용 기능 추가

주문 금액과 무관하게 배송비를 0원으로 만드는 쿠폰을 지원한다.
쿠폰 적용 여부는 OrderService에서 판단한다.

Closes #3
```

```
refactor(order): 배송비 계산 로직을 별도 메서드로 분리
```

```
test(order): 쿠폰 적용 시 배송비 0원 검증 테스트 추가
```