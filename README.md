# nextstep-shop

쇼핑몰 주문·할인·환불 도메인을 **Cucumber 기반 ATDD**로 개발하는 NextStep 교육용 프로젝트입니다.

## 기술 스택

- Java 21, Spring Boot 2.7.18, Gradle 8.14.3
- Cucumber 7 + JUnit 5, Testcontainers(PostgreSQL), RestAssured
- Liquibase

## 실행

JDK 21이 필요합니다. 인수 테스트를 실행하려면 Docker가 실행 중이어야 합니다.

```bash
./gradlew test             # 단위 테스트
./gradlew acceptanceTest   # 인수 테스트
./gradlew check            # 단위 + 인수 테스트
```

애플리케이션을 직접 실행할 때는 로컬 DB(PostgreSQL)를 먼저 띄웁니다. 인수 테스트는 Testcontainers DB를 쓰므로 로컬 DB가 필요 없습니다.

```bash
docker compose up -d       # 로컬 DB 실행 (localhost:5432/nextstep_shop)
./gradlew bootRun          # 애플리케이션 실행
docker compose down        # 로컬 DB 종료 (데이터는 볼륨에 남는다)
```

## 도메인 모델링

[요구사항](docs/requirements/요구사항.md)과 [용어 사전](docs/ddd/glossary.md)을 기반으로 한다.
용어 사전처럼 한글명과 영문명을 둘 다 표기하며, 규칙 번호(BR-n, EX-n)는 요구사항을 가리킨다.

### 회원(`Member`)

- 회원(`Member`)은 회원 정보를 가진다.
  - 회원의 이름(name)을 가진다.
  - 회원의 현재 등급(`Grade`)을 가진다.
  - 결제에 사용할 카드 번호(cardNo)를 가진다.
  - 주문 완료 안내를 받을 이메일(email)을 가진다.
- 회원(`Member`)은 회원 행위를 가진다.
  - 방문자가 이름으로 가입하면(join) 일반 등급의 회원이 된다. (BR-1)
  - 등급을 바꿀 수 있다(changeGrade). 바꾼 등급은 이후 조회에 보이고, 과거 주문에는 영향이 없다. (BR-2, BR-3)

- 등급(`Grade`)은 등급 정보를 가진다.
  - 일반(`NORMAL`)을 표현한다.
  - 골드(`GOLD`)를 표현한다.
  - VIP(`VIP`)를 표현한다.

### 상품(`Product`)

- 상품(`Product`)은 상품 정보를 가진다.
  - 상품의 이름(name)을 가진다.
  - 상품의 현재 판매가(price)를 가진다.
  - 팔 수 있는 수량인 재고(stock)를 가진다.
- 상품(`Product`)은 상품 행위를 가진다.
  - 운영자가 이름·가격·재고로 등록한다(register). 등록한 상품은 목록에서 조회된다. (BR-4, BR-5)
  - 주문이 성립하면 주문 수량만큼 재고를 차감한다(decreaseStock). (BR-6)
  - 재고가 주문 수량보다 적으면 주문을 거부한다. (EX-3)

### 쿠폰(`Coupon`)

- 쿠폰(`Coupon`)은 쿠폰 정보를 가진다.
  - 외부 식별자인 쿠폰 코드(code)를 가진다.
  - 쿠폰 종류(`CouponType`)를 가진다.
  - 정액 할인의 할인 금액(amount)을 가진다.
  - 정률 할인의 할인율(rate)을 가진다.
  - 정률 할인의 할인 한도(discountLimit)를 가진다. 선택 항목이며, 없으면 한도 없는 기존 정률 쿠폰과 같다. (BR-10)
- 쿠폰(`Coupon`)은 쿠폰 행위를 가진다.
  - 운영자가 쿠폰 코드와 혜택으로 등록한다(register). 회원에게 지급하는 "발급"과 다른 개념이며, 발급은 이 시스템에 없다. (BR-8)
  - 할인 한도를 지정한 등록에서 할인율이 1 미만이거나 100을 초과하면 거부한다. (BR-11, EX-4)
  - 할인 한도가 1원 미만이면 등록을 거부한다. 0은 "한도 없음"이 아니다. (BR-12, EX-5)
  - 쿠폰 코드로 조회하면 등록한 혜택 값이 그대로 보인다. 한도 없는 쿠폰의 할인 한도는 null이다. (BR-9)
  - 자신이 주는 혜택(`CouponBenefit`)을 만든다(benefit).

- 쿠폰 종류(`CouponType`)는 쿠폰 종류 정보를 가진다. API·DB에서 숫자 코드로 표현한다.
  - 정액 할인(`FIXED_AMOUNT`, 1)을 표현한다.
  - 정률 할인(`FIXED_RATE`, 2)을 표현한다.
  - 무료 배송(`FREE_SHIPPING`, 3)을 표현한다.

- 혜택(`CouponBenefit`)은 쿠폰이 주문에 주는 것을 표현한다.
  - 정액 할인(`FixedAmountDiscount`)은 등급 할인 후 금액에서 할인 금액을 뺀다. 등급 할인 후 금액까지만 할인된다. (BR-18)
  - 정률 할인(`FixedRateDiscount`)은 등급 할인 후 금액 × 할인율 ÷ 100을 할인하며, 원 단위 미만은 버린다. (BR-19)
  - 할인 한도 정률 할인(`LimitedRateDiscount`)은 정률 할인하되, 할인액이 할인 한도를 초과하면 한도만큼만 할인한다. (BR-20)
  - 무료 배송(`FreeShipping`)은 금액을 깎지 않고 배송비를 면제한다. (BR-23)

- 사용 조건(`CouponUsagePolicy`)은 누가 쿠폰을 쓸 수 있는지를 표현한다.
  - VIP 회원은 무료 배송 쿠폰을 사용할 수 없다. 사용하려 하면 주문을 거부한다. (BR-15, EX-7)

### 주문(`Order`)

- 주문(`Order`)은 주문 시점 사실의 불변 기록으로, 주문 정보를 가진다.
  - 주문 당시 회원 등급(memberGrade)을 가진다. 이후 등급이 바뀌어도 과거 주문은 바뀌지 않는다. (BR-3)
  - 고객이 주문한 주문 항목들(`OrderLines`)을 가진다.
  - 주문에 적용한 적용 쿠폰(`AppliedCoupon`)을 가진다. 없을 수 있고, 한 주문에 최대 하나다. (BR-14)
  - 주문이 들어온 주문 날짜(orderedAt)를 가진다. 일요일 할인의 판정 기준이다. (BR-25)
- 주문(`Order`)은 주문 행위를 가진다.
  - 할인 전 상품 금액(itemTotal)을 답한다 — 주문 항목 금액의 합이다.
  - 주문이 성립하면 회원의 카드로 결제 금액을 결제하고, 회원의 이메일로 주문 완료 안내를 보낸다. (BR-27)

- 주문 항목(`OrderLine`)은 주문 당시 상품의 스냅샷으로, 주문 항목 정보를 가진다.
  - 주문 당시 상품명(productName)을 가진다.
  - 주문 당시 가격(price)을 가진다. 이후 상품 가격이 바뀌어도 과거 주문은 바뀌지 않는다. (BR-7)
  - 주문 수량(quantity)을 가진다.
  - 주문 금액(amount)을 답한다 — 주문 당시 가격 × 수량이다.

- 적용 쿠폰(`AppliedCoupon`)은 적용 쿠폰 정보를 가진다.
  - 어떤 쿠폰이었는지 쿠폰 코드(couponCode)를 가진다.
  - 주문 시점의 혜택(`CouponBenefit`)을 값으로 보존한다.

- 결제 금액 계산(`OrderPricingPolicy`)은 결제 금액을 계산한다.
  - 상품 금액 → 등급 할인 → 쿠폰 할인 → 배송비 → 일요일 할인 순서로 계산한다. 각 단계는 다른 단계의 규칙을 바꾸지 않는다. (BR-16, BR-24)
  - 최종 결제 금액은 0원 미만이 되지 않는다. (BR-26)

- 등급 할인(`GradeDiscountPolicy`)은 주문 당시 등급에 따라 상품 금액을 할인한다.
  - VIP는 10%, 골드는 5%를 할인하며 원 단위 미만은 버린다. 일반은 할인이 없다. (BR-17)

- 배송비(`ShippingFeePolicy`)는 배송비 부과 여부를 정한다.
  - 할인된 상품 금액이 50,000원 미만이면 3,000원을 부과한다. (BR-21)
  - VIP 회원은 부과하지 않는다. (BR-22)
  - 무료 배송 쿠폰을 적용한 주문은 부과하지 않는다. 단, 무료 배송 자격은 할인 전 상품 금액이 10,000원 이상일 때만 주어진다. (BR-23)
  - 쿠폰 할인이 커도 배송비 규칙은 그대로다 — 쿠폰 초과분이 배송비를 깎아주지 않는다. (BR-24)

- 일요일 할인(`SundayDiscountPolicy`)은 요일에 따른 추가 할인을 정한다.
  - 일요일에 주문하면 1,000원을 추가로 할인한다. (BR-25)

## 출처

프로젝트 초기 설정은 [Setup Cucumber, Testcontainers, JUnit5 in Spring Boot](https://datmt.com/backend/java/javaee/setup-cucumber-testcontainers-junit5-in-spring-boot-project/)를 바탕으로 했습니다.
