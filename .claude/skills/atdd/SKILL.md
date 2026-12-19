---
name: atdd
description: Cucumber 기반 ATDD 사이클을 진행한다. "spec"은 docs/requirements의 요구사항을 분석해 @todo 시나리오와 API 계약을 작성하고 리뷰를 위해 멈춘다. "next"는 @todo 시나리오 하나를 Red → 단위 TDD → Green → 리팩토링 → 커밋까지 진행하고 멈춘다. "all"은 feature 하나의 @todo 시나리오를 전부 그 사이클로 진행한다. 사용자가 "/atdd spec", "/atdd next", "/atdd all", "요구사항으로 시나리오 뽑아줘", "다음 시나리오 진행해줘" 등으로 요청할 때 사용한다.
---

# ATDD 사이클

인수 테스트 주도 개발을 세 단계 명령으로 진행한다. 모든 단계에서 공통 원칙:

- 커밋은 `/commit` 스킬의 AngularJS Commit Conventions를 따른다.
- 요구사항이 모호하면 **가정하지 말고 PO(사용자)에게 질문**하고, 결정을
  `docs/decision-log.md`에 날짜와 함께 기록한다.
- Red 커밋(`test(acceptance):`)은 구현 커밋보다 반드시 앞서야 하고,
  Red 커밋 이후 `.feature` 파일과 스텝 정의의 **검증 로직은 바꾸지 않는다**
  (스텝 추가는 허용, 기대값 수정은 금지 — 기대값이 틀렸으면 PO 확인 후 별도 커밋).

## 전제: @todo 태그 필터

아직 구현하지 않은 시나리오는 `@todo` 태그를 달아 두고, 일반 테스트 실행에서
제외한다. `RunCucumberTest`에 다음 설정이 없으면 **최초 1회** 추가하고 별도
커밋(`chore(acceptance): @todo 시나리오 제외 필터 추가`)한다:

```java
@ConfigurationParameter(key = FILTER_TAGS_PROPERTY_NAME, value = "not @todo")
```

(`io.cucumber.junit.platform.engine.Constants.FILTER_TAGS_PROPERTY_NAME`)

---

## /atdd spec [요구사항 파일명]

요구사항을 인수 조건으로 번역하는 단계. **코드는 건드리지 않는다.**

1. `docs/requirements/` 아래 요구사항 문서를 읽는다. 인자가 없으면 목록을
   보여주고 어떤 문서인지 사용자에게 확인한다.
2. 요구사항을 분석해 인수 조건 목록을 만든다. 모호하거나 빠진 규칙
   (경계값, 예외 흐름, 거절 사유 등)은 PO에게 질문하고 `docs/decision-log.md`에 기록한다.
3. 확정한 인수 조건을 해당 도메인의 `src/acceptance/resources/features/*.feature`에
   시나리오로 작성한다. 규칙:
   - 시나리오마다 `@todo` 태그를 단다 (아직 구현 전이므로).
   - 구체적인 값과 도메인 언어(한국어)로 쓴다. 기존 스텝 표현을 재사용한다.
   - 결제 금액 등 날짜에 영향받는 시나리오는 `Given 오늘은 "요일"이다`로 전제를 명시한다.
4. **API 계약**을 `docs/requirements/<도메인>.md`의 API 표를 기준으로 구체화해
   `docs/api/<도메인>.md`에 기록한다: 메서드·경로·요청/응답 본문 예시·상태 코드·
   오류 응답(`ErrorResponse` 형식). 이미 있으면 갱신한다.
5. 전체 테스트(`./gradlew acceptanceTest`)가 여전히 통과하는지 확인한다
   (@todo 필터 덕에 새 시나리오는 실행되지 않아야 한다).
6. 커밋: `test(acceptance): <도메인> 인수 조건 시나리오 초안 작성 (@todo)`
   — feature 파일, API 계약, decision-log를 함께 담는다.
7. **멈추고 사람 리뷰를 요청한다.** 시나리오 목록과 열린 질문을 요약해 보여주고,
   사용자가 직접 수정하거나 승인할 때까지 다음 단계로 가지 않는다.

## /atdd next [시나리오 이름]

@todo 시나리오 **하나**를 완성하는 단계. 인자가 없으면 feature 파일의
첫 번째 `@todo` 시나리오를 선택하고, 어떤 시나리오인지 먼저 알린다.

1. **Red**: 선택한 시나리오의 `@todo` 태그를 제거하고, 필요한 스텝 정의를
   추가한다(검증 로직 포함). `./gradlew acceptanceTest`로 **해당 시나리오만
   실패**하고 나머지는 통과함을 확인한다.
   커밋: `test(acceptance): <시나리오 요약> 인수 테스트 추가 (Red)`
2. **설계**: 시나리오를 통과시키는 데 필요한 도메인 규칙이 어디 살아야 하는지
   정한다 (docs/rule/domain-rule.md의 구현 규칙 준수). 필요하면 워킹 스켈레톤
   (컨트롤러 → 서비스 → 빈 도메인)을 먼저 만든다.
3. **단위 TDD**: 도메인 규칙마다 `src/test`에 단위 테스트를 먼저 작성해 Red를
   확인하고, 최소 구현으로 Green을 만든다. 기존 fixture/fake
   (`nextstep.fixture.*`, `nextstep.fake.*`)를 재사용한다.
4. **Green**: `./gradlew acceptanceTest`로 인수 시나리오가 통과함을 확인한다.
5. **리팩토링**: 중복 제거, 이름 정리, domain-rule.md 위반 정리.
   `./gradlew check`로 Green 유지 확인.
6. 커밋: 구현 내용에 맞는 type(`feat`/`fix`)으로. 단위 테스트는 구현 커밋에
   포함하고, 리팩토링이 크면 `refactor:`로 분리한다.
7. **멈춘다.** 진행한 시나리오, 커밋 목록, 남은 @todo 개수를 요약한다.

## /atdd all [feature 파일명]

feature **하나**의 @todo 시나리오를 전부 처리한다. 인자가 없으면 @todo가 남아
있는 feature를 보여주고 사용자에게 확인한다.

1. 대상 feature의 `@todo` 시나리오를 위에서부터 하나씩 `/atdd next` 사이클
   (Red 커밋 → 단위 TDD → Green → 리팩토링 → 구현 커밋)로 진행한다.
   시나리오 사이에는 멈추지 않는다.
2. 도중에 요구사항 모호함을 만나면 그 시나리오만 PO에게 질문하고 멈춘다
   (앞서 끝낸 시나리오의 커밋은 유지).
3. 모든 시나리오가 끝나면 `./gradlew check`로 **단위 + 인수 전체** 통과를
   확인하고, 시나리오별 커밋 목록과 함께 결과를 보고한다.