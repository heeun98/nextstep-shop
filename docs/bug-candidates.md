# 버그 가능성 분석 (2026-12-19, step3 기준)

시스템을 요구사항(docs/requirements, docs/rule, 각 정책 주석)과 대조해
**요구사항대로 동작하지 않을 가능성이 높은 순서**로 정리했다.
코드는 바꾸지 않았고, 각 항목에 근거 위치와 재현 시나리오를 남긴다.

---

## 1. 빈 이름으로 회원 가입이 된다 — 명시된 요구사항 위반

**요구사항** (docs/requirements/member.md)
> 회원 이름은 비어 있을 수 없다. 가입이 거절되면 거절 사유를 알려 준다.
> (완료 기준) 이름 규칙과 처음 등급 규칙은 도메인 객체에 있고, 단위 테스트가 있다.

**현재 동작**
- `Member.join(name)`(member/domain/Member.java)에 이름 검증이 없다.
  `MemberService.join`, `MemberController`, `MemberRequest` 어디에도 없다.
- `name = ""` 또는 공백: DB의 `NOT NULL`은 빈 문자열을 막지 못하므로 **201 Created로 가입 성공**.
- `name = null`: JPA insert가 DB `NOT NULL`에 걸려 `DataIntegrityViolationException`
  → `GlobalExceptionHandler`가 `BusinessRuleException`만 처리하므로 **사유 없는 500**.
  "거절 사유를 알려 준다"는 요구가 두 경로 모두에서 깨진다.

**재현**: `POST /members {"name": ""}` → 201.

**제안**: `Member.join`에서 blank 검증 후 `BusinessRuleException`을 던지고 단위 테스트 추가.

---

## 2. 음수 수량으로 주문하면 재고가 늘고 결제 금액이 음수가 된다

**요구사항**: 주문은 재고를 차감하고(Product.decreaseStock 주석), 결제 금액을 지불한다.

**현재 동작**: 수량에 대한 양수 검증이 어디에도 없다 (`OrderRequest` → `OrderCommand.OrderItem` → `PurchaseItem`).
- `Product.decreaseStock(quantity)` (product/domain/Product.java:38)는
  `stock < quantity`만 검사한다. `quantity = -5`면 검사를 통과하고 `stock -= -5`로 **재고가 5개 증가**한다.
- `OrderLine.amount() = price * quantity`가 음수가 되어 **결제 금액이 음수**(사실상 환불)로 내려간다.
- `quantity = 0`도 통과한다 (0개 주문으로 배송비만 결제).

**재현**: `POST /orders {"memberId":1, "productIds":[1], "quantities":[-5]}`
→ 재고 +5, `paymentClient.pay(card, 음수)`.

**제안**: 수량 양수 검증을 도메인(OrderItem 또는 OrderLine 생성자)에 두기.

---

## 3. 정액 쿠폰이 상품 금액보다 크면 결제 금액이 음수가 된다

docs/ddd/00-analysis.md S4에 "알려진 구멍"으로 이미 기록된 항목.

**현재 동작**
- `CouponBenefit.FixedAmountDiscount.applyDiscount = total - amount`
  (coupon/domain/CouponBenefit.java) — 하한이 없다.
- 10,000원 주문에 50,000원 쿠폰: 할인된 금액 -40,000원
  → `ShippingFeePolicy`는 `-40000 < 50000`이라 배송비 3,000원을 더하고
  → 최종 **-37,000원을 결제**한다.

**제안**: 할인 결과에 `Math.max(0, …)` 하한, 장기적으로는 `Money` 값 객체(분석 문서 S4 제안과 동일).

---

## 4. 일요일 할인이 소액 주문의 결제 금액을 음수로 만든다

**요구사항**: 일요일 주문은 1,000원을 추가로 할인한다 (SundayDiscountPolicy 주석).
"할인"이 결제 금액을 음수로 만드는 것까지 의도했다고 보기 어렵다.

**현재 동작**: `OrderPricingPolicy.paymentTotalOf`가 배송비까지 더한 뒤 무조건 1,000원을 뺀다.
- VIP가 500원 상품 1개를 일요일에 주문: 등급 할인 450원 + 배송비 0원(VIP) - 1,000원 = **-550원 결제**.
- 결제 금액이 1,000원 미만인 모든 주문에서 같은 문제가 난다.

**제안**: 3번과 함께 최종 금액에 0 하한을 두거나, 일요일 할인을 "최대 결제 금액까지"로 정의하고 PO 확인.

---

## 5. 쿠폰 등록 시 할인율·할인액 검증이 없다

**현재 동작**: `CouponService.register`와 `Coupon` 생성자가 값을 그대로 저장한다.
- `rate = 150`인 정률 쿠폰 → `total - total*150/100`으로 **음수 결제**.
- `rate = -10` → 할인 쿠폰이 **할증**으로 동작.
- `amount = -1000`인 정액 쿠폰도 마찬가지로 금액을 올린다.
- 쿠폰 종류와 무관한 필드(정액 쿠폰의 rate 등)도 아무 값이나 들어간다.

**재현**: `POST /coupons {"code":"X","type":2,"rate":150}` 후 해당 쿠폰으로 주문.

**제안**: `Coupon` 생성자(또는 `CouponBenefit.from`)에서 종류별 범위 검증
(정률 0~100, 정액 ≥ 0).

---

## 6. 상품 가격·재고를 음수로 등록할 수 있다

**현재 동작**: `Product` 생성자와 `ProductService.register`에 검증이 없다.
DB도 `NOT NULL`뿐이라 음수가 그대로 저장된다.
- 가격 -10,000원 상품을 주문하면 주문 금액이 음수가 되고,
  배송비 판정(`< 50000`)과 결제까지 그대로 흘러간다.
- 재고 -5로 등록된 상품은 어떤 수량으로도 주문 불가(의도인지 불명).

**제안**: `Product` 생성자에서 가격 ≥ 0, 재고 ≥ 0 검증.

---

## 7. 예외가 "거절 사유" 없이 500으로 새는 경로들

**요구사항**: 거절 시 사유를 알려 준다 (member.md; GlobalExceptionHandler의 존재 이유).

`GlobalExceptionHandler`는 `BusinessRuleException`만 400으로 변환한다. 다음은 전부 **빈 사유의 500**:
- 쿠폰 코드 중복 등록 — DB `UNIQUE` 제약 위반(`DataIntegrityViolationException`).
  사전 중복 검사가 없다.
- 알 수 없는 쿠폰 종류 — `CouponType.from`이 `IllegalArgumentException`을 던진다.
- `POST /orders`에 `productIds`나 `quantities`가 누락되면 `OrderRequest.toCommand`에서 NPE.

**제안**: 위 입력 오류를 `BusinessRuleException`으로 승격하거나 핸들러에 해당 예외 매핑 추가.

---

## 8. 가입한 회원은 카드번호·이메일이 null인 채 주문된다

**현재 동작**: `Member.join`은 `cardNo = null, email = null`로 저장하고,
주문 시 `paymentClient.pay(null, total)`, `emailSender.send(null, …)`가 호출된다.
현재 구현(`LoggingPaymentClient`, `LoggingEmailSender`)은 로그만 남겨서 **티가 안 나지만**,
실제 결제·메일 연동을 붙이는 순간 가입 회원의 모든 주문이 실패한다.
인수 테스트도 로깅 구현 위에서 돌기 때문에 이 구멍을 잡지 못한다.

**제안**: 주문 시 결제 수단 보유 검증을 추가하거나, 결제 수단 등록 플로우를 요구사항으로 확정
(docs/ddd/00-analysis.md S6의 "cardNo가 Member에" 논점과 연결).

---

## 9. 주문 트랜잭션 안의 외부 호출 — 부분 실패 시 정합성 깨짐

docs/ddd/00-analysis.md S3에 기록된 구조 문제지만, 버그로 드러나는 경로를 명시해 둔다.

`OrderService.order()` 한 트랜잭션에서 재고 차감 → 결제 → 메일 순으로 실행된다.
- **메일 발송이 실패하면**: 이미 `paymentClient.pay`는 실행됐는데 트랜잭션이 롤백되어
  재고 차감·주문이 사라진다 → **돈만 나간 주문**.
- 결제가 느리면 그동안 DB 커넥션과 상품 row 잠금을 물고 있는다.

**제안**: 메일은 커밋 후 이벤트(`OrderPlaced`)로 분리. 결제 실패/성공과 트랜잭션 경계는 전술 설계에서 결정.

---

## 요약 (우선순위순)

| # | 증상 | 근거 요구사항 | 심각도 |
|---|---|---|---|
| 1 | 빈 이름 가입 허용, null 이름은 사유 없는 500 | member.md 명시 규칙 | 높음 |
| 2 | 음수 수량 주문 → 재고 증가 + 음수 결제 | 재고 차감·결제 규칙 | 높음 |
| 3 | 정액 쿠폰 > 주문 금액 → 음수 결제 | 할인 정책 (알려진 구멍) | 높음 |
| 4 | 일요일 소액 주문 → 음수 결제 | 일요일 할인 정책 | 중간 |
| 5 | 쿠폰 rate/amount 무검증 → 음수 결제·할증 | 쿠폰 등록 | 중간 |
| 6 | 음수 가격·재고 상품 등록 가능 | 상품 등록 | 중간 |
| 7 | 중복 쿠폰 코드 등 500 + 사유 누락 | 거절 사유 안내 | 중간 |
| 8 | 가입 회원 주문 시 카드·이메일 null | 주문·결제 플로우 | 잠복 |
| 9 | 트랜잭션 내 외부 호출, 부분 실패 정합성 | 아키텍처(S3) | 잠복 |

공통 뿌리는 둘이다: **(a) 금액·수량에 하한이 없다**(2·3·4·5·6 — `Money`/수량 값 객체로
한 번에 막을 수 있다), **(b) 경계 입력 검증이 도메인에 없다**(1·5·6·7).
