---
name: atdd
description: Cucumber 기반 ATDD 사이클을 진행한다. "spec"은 docs/requirements의 요구사항을 분석해 @todo 시나리오와 API 계약을 작성하고 사람 리뷰를 위해 멈춘다. "next"는 @todo 시나리오 하나를 Red → 단위 TDD → Green → 리팩토링 → 커밋까지 진행하고 멈춘다. "all"은 feature 하나의 @todo 시나리오를 전부 그 사이클로 진행한다. 사용자가 "/atdd spec", "/atdd next", "/atdd all", "요구사항으로 시나리오 뽑아줘", "다음 시나리오 진행해줘" 등으로 요청할 때 사용한다.
argument-hint: "[spec|next|all] [요구사항 문서 또는 feature 이름]"
---

# ATDD 사이클

```
요구사항(docs/requirements/*.md)
        │  /atdd spec
        ▼
@todo 시나리오(.feature) + API 계약(docs/api/*.md) + 가정 목록 ──▶ 커밋, 멈춤
        │
        ▼  ★ 사람 리뷰 (승인 전에는 next로 넘어가지 않는다)
        │
        ▼  /atdd next (시나리오 하나)          /atdd all = next 반복
@todo 제거 → RED 확인 → Red 커밋
   → 단위 TDD(Red→최소 구현→Green 반복)
   → 인수 GREEN → 리팩토링 → ./gradlew check → 구현 커밋, 멈춤
```

| 명령 | 인자 | 하는 일 | 끝나는 조건 |
|---|---|---|---|
| `/atdd spec` | 요구사항 문서명 | 시나리오·API 계약·가정 목록 작성 | 커밋 후 리뷰 대기 |
| `/atdd next` | feature 이름 | 맨 위 @todo 시나리오 하나 구현 | 구현 커밋 후 멈춤 |
| `/atdd all` | feature 이름 | 그 feature의 @todo 전부 next 반복 | @todo 없음 + check 통과 |
| 인자 없음 | — | 상태를 보고 선택 | 아래 "인자가 없을 때" |

## 프로젝트 설정 (확인된 값)

- 전체 검사: `./gradlew check` (단위 + 인수) / 인수만: `./gradlew acceptanceTest` / 단위만: `./gradlew test`
- 스택: Cucumber 7.10.1 + RestAssured + Testcontainers(PostgreSQL) + cucumber-spring
- feature: `src/acceptance/resources/features/<도메인>.feature` (한국어, 구체적 값.
  날짜에 영향받는 시나리오는 `Given 오늘은 "요일"이다`로 전제를 명시)
- step definition: `src/acceptance/java/nextstep/acceptance/steps/<도메인>Steps.java`,
  지원 코드(API 클라이언트·TestClock·ScenarioContext)는 같은 패키지의 `support/`
- 커밋: `/commit` 스킬의 AngularJS Commit Conventions
- 단위 테스트: `src/test/java/nextstep/**` — fixture는 `nextstep.fixture.*`, fake는 `nextstep.fake.*` 재사용
- 도메인 구현 규칙: `docs/rule/domain-rule.md` 준수

### 전제: @todo 필터 (최초 1회)

`RunCucumberTest`에 아래 설정이 없으면 추가하고 `chore(acceptance): @todo 시나리오 제외 필터 추가`로
별도 커밋한다. 이 필터가 없으면 미구현 시나리오가 전체 검사를 깨뜨린다.

```java
@ConfigurationParameter(key = FILTER_TAGS_PROPERTY_NAME, value = "not @todo")
// io.cucumber.junit.platform.engine.Constants.FILTER_TAGS_PROPERTY_NAME
```

## /atdd spec [요구사항 문서] — 명세 단계

이 단계에서는 프로덕션 코드와 step definition 구현을 작성하지 않는다.

1. `docs/requirements/` 아래 문서를 읽고 인수 조건을 시나리오로 뽑는다.
   정상 흐름 / 예외 흐름 / 경계값을 구분해서 도출한다.
2. `src/acceptance/resources/features/<도메인>.feature`를 작성한다.
   - 모든 시나리오에 `@todo` 태그를 붙인다.
   - 순서는 구현 순서대로 — 가장 단순한 정상 흐름이 맨 위.
   - 기존 스텝 표현을 먼저 재사용한다.
3. 시나리오가 요구하는 API 계약(엔드포인트, 요청/응답 필드, 상태 코드,
   `ErrorResponse` 형식)을 `docs/api/<도메인>.md`에 남긴다. 이미 있으면 갱신한다.
4. 요구사항이 모호해서 가정한 부분은 **가정 목록**으로 `docs/decision-log.md`에
   날짜와 함께 적는다.
5. `./gradlew acceptanceTest`가 여전히 통과하는지 확인하고(@todo 필터 덕에 새
   시나리오는 실행되지 않아야 한다) 커밋한다:
   `test(acceptance): <도메인> 인수 조건 시나리오 초안 작성 (@todo)`
6. **멈춘다.** 시나리오 목록, 가정 목록, 리뷰할 때 봐야 할 지점(특히 경계값과
   가정에 기댄 시나리오)을 보고하고, 사용자가 승인할 때까지 구현으로 가지 않는다.

## /atdd next [feature] — 시나리오 하나 구현

1. 대상 feature에서 **맨 위** `@todo` 시나리오 하나를 고르고 `@todo`를 뗀다.
   어떤 시나리오인지 먼저 알린다.
2. **Red**: 필요한 step definition을 추가(기존 것 우선 재사용)하고
   `./gradlew acceptanceTest`로 **해당 시나리오만 실패**함을 확인한다.
   - 실패 이유가 "기능이 없어서"인지 확인한다. 컴파일 오류·설정 문제로 실패한
     거면 그것부터 고친 뒤 다시 RED를 확인한다.
   - 커밋: `test(acceptance): <시나리오 요약> 인수 테스트 추가 (Red)`
3. **단위 TDD**: 시나리오를 통과시키는 데 필요한 도메인 규칙마다
   `src/test`에 단위 테스트 실패 → 최소 구현 → 통과를 반복한다.
   필요하면 워킹 스켈레톤(컨트롤러 → 서비스 → 빈 도메인)을 먼저 만든다.
4. **Green**: `./gradlew acceptanceTest`로 인수 시나리오 통과를 확인한다.
5. **리팩토링**: 중복 제거, 이름 정리, domain-rule.md 위반 정리.
6. `./gradlew check` 통과를 확인하고 구현 커밋(`feat`/`fix`, 단위 테스트 포함.
   리팩토링이 크면 `refactor:`로 분리)을 남기고 **멈춘다**.
7. 구현한 시나리오, 추가한 테스트, 커밋 목록, 남은 @todo 개수를 보고한다.

## /atdd all [feature] — 남은 시나리오 전부

1. feature 하나의 `@todo` 시나리오를 위에서부터 next 사이클(Red 커밋 → 단위
   TDD → Green → 리팩토링 → 구현 커밋)로 반복한다. 시나리오 사이에는 멈추지 않는다.
2. 도중에 "멈추고 보고해야 하는 경우"를 만나면 그 시나리오에서 멈춘다.
   앞서 끝낸 시나리오의 커밋은 유지한다.
3. 그 feature에 @todo가 없고 `./gradlew check`가 통과하면, 시나리오별 커밋
   목록과 함께 결과를 보고하고 끝낸다.

## 인자가 없을 때

상태를 보고 고른다:
- feature가 없는 요구사항 문서가 `docs/requirements/`에 있으면 → `spec`
- `@todo`가 남은 feature가 있으면 → `next`
- 후보가 여러 개면 목록을 보여주고 사용자에게 물어본다.

## 반드시 지킬 규칙

- 구현 단계에서 시나리오 문장(Given/When/Then)이나 기대값을 고쳐서 통과시키지
  않는다. 명세가 틀렸다고 판단되면 멈추고 이유를 보고한다.
  — 인수 테스트는 승인된 명세라서, 구현이 명세를 고치면 리뷰가 무효가 된다.
- 기존 테스트를 삭제하거나 단언을 약하게 만들지 않는다.
  — 통과는 기능이 아니라 테스트를 깎아서도 만들 수 있기 때문이다.
- 한 번에 시나리오 하나만 다루고, 다음 시나리오에 필요한 코드를 미리 만들지 않는다.
  — 미리 만든 코드는 RED를 못 보게 해서 테스트가 검증력을 잃는다.
- RED를 확인하지 않고 구현을 시작하지 않는다.
  — 실패를 못 본 테스트는 아무것도 검증하지 않았을 수 있다.
- step definition은 기존 것을 먼저 재사용하고, 없을 때만 추가한다.
  — 같은 문장이 스텝마다 다르게 해석되면 시나리오를 믿을 수 없게 된다.

## 멈추고 보고해야 하는 경우

- 같은 테스트가 **3번** 시도해도 통과하지 않을 때 — 접근이 틀렸을 가능성이 크다.
- 요구사항끼리 충돌하거나, 시나리오대로 구현하려면 기존 시나리오가 깨질 때.
- DB 스키마 변경처럼 되돌리기 어려운 작업이 필요할 때 — 이 프로젝트는
  **Liquibase**(`src/main/resources/db/changelog.xml` + `db/sql/*.sql`,
  `ddl-auto=validate`)를 쓰므로, 체인지로그 추가 전에 사용자 확인을 받는다.