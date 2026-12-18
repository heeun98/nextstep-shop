# 쿠폰·주문 도메인 개념 그래프

step2 쿠폰 리팩터링이 끝난 시점의 개념 지도. 어떤 객체가 어떤 객체를
알고(→), 무엇이 애그리거트(A)이고 무엇이 값(V)인지, 경계에서 모양이
어떻게 바뀌는지를 한 장으로 남긴다.

## 패키지 의존 그래프

화살표는 "안다(import)"는 뜻이다. 전부 한 방향이고 순환이 없다.

```
            ┌────────────┐
            │   member   │  Member(A), Grade(V)
            └────────────┘
               ▲        ▲
        Grade만 │        │ Grade만
            ┌──┴───┐    │
            │coupon│◄───┤
            └──────┘    │
               ▲     ┌──┴──┐
   CouponBenefit,    │order│
   Coupon, Reader,   └─────┘
   UsagePolicy
```

- **member**: 아무도 모른다. 가장 안정적인 뿌리.
- **coupon → member**: `CouponUsagePolicy`가 `Grade`(값)만 받는다.
  Member 애그리거트는 모른다.
- **order → coupon, member**: 조합 지점. 주문은 쿠폰과 회원의 값들을
  모아 자기 사실로 보존한다.

## 소유 트리 — 애그리거트는 값을 품고, 값은 부모를 모른다

화살표가 전부 아래로만 흐른다(루트 → 리프). 리프는 부모를 모르므로
어느 트리에나 꽂힐 수 있다.

```
Coupon (A)                      Order (A)
 ├── id, code                    ├── memberGrade: Grade (V)      ← Member에서 포착
 └── benefit: CouponBenefit (V)  ├── orderLines: OrderLines (V)
      sealed                     │     └── OrderLine (V)          ← Product에서 스냅샷
      ├ FixedAmountDiscount      │          (productName, price, quantity)
      ├ FixedRateDiscount        ├── appliedCoupon: AppliedCoupon (V)
      └ FreeShipping             │     └── (couponCode, benefit)  ← Coupon에서 기록
                                 └── orderedAt: LocalDate (V)     ← Clock에서 포착
```

Order의 네 필드는 전부 **주문 시점의 사실**이다. 원본(Member, Product,
Coupon, 시계)은 계속 변하지만, 주문 생성 순간에 딱 한 번 값을 꺼내
박제하고 그 뒤로는 아무도 원본을 다시 보지 않는다.

## 애그리거트 사이를 건너는 법 — 값으로만

애그리거트가 다른 애그리거트를 직접 참조하는 곳은 한 군데도 없다.
건널 때는 항상 작고 불변인 값으로 건넌다.

| 건너는 곳 | 애그리거트 대신 | 건너는 값 |
|---|---|---|
| Order → 회원 | ~~Member~~ | `Grade` |
| Order → 상품 | ~~Product~~ | `OrderLine`(이름·가격 스냅샷) |
| Order → 쿠폰 | ~~Coupon~~ | `AppliedCoupon`(code + benefit) |
| CouponUsagePolicy → 회원 | ~~Member~~ | `Grade` |

## 행위자(정책·조율자) 그래프

주문 한 건이 흐르는 길. 괄호는 각 행위자가 받는 입력의 폭 —
"쓰는 만큼만 받는다"는 그라데이션이 보인다.

```
OrderController ─ toCommand() ─► OrderService (조율: 한 사건 = 한 줄)
                                   │
        ┌──────────────┬───────────┼──────────────┬─────────────┐
        ▼              ▼           ▼              ▼             ▼
  MemberReader    purchaseAll  CouponApplier  OrderPricingPolicy  Payment/Email
  (회원 조회)     (재고 차감 +  (쿠폰 조회 →    (Order 전체)
                  OrderLine     UsagePolicy 검증
                  스냅샷)       → AppliedCoupon)
                                               │
                              ┌────────────────┼─────────────────┐
                              ▼                ▼                 ▼
                     GradeDiscountPolicy  ShippingFeePolicy  SundayDiscountPolicy
                     (Grade, int)         (Order, int)       (LocalDate)
```

- `CouponUsagePolicy`(coupon): 쿠폰의 사용 조건 — "누가 이 쿠폰을 쓸 수
  있나". 자격 없는 쿠폰은 Order가 태어나기 전에 거부된다.
- `CouponApplier`(order): 재료는 coupon 쪽이지만 산출물(`AppliedCoupon`)과
  소비자(OrderService)가 order라서 order에 산다. OrderLine이 product가
  아니라 order에 사는 것과 같은 이유.
- `OrderPricingPolicy`: Order의 필드 4개를 4개 다 쓰므로 Order를 통째로
  받는다. 하위 정책들은 필요한 것이 좁아질수록 파라미터도 좁아진다.

## 경계에서의 모양 변화 — 평평함은 경계에만

다형성이 없는 세계(DB 컬럼, JSON)와 도메인 사이의 번역.

```
   DB coupon 테이블          domain                     API
 type│amount│rate   ──►   CouponBenefit (sealed)  ──►  type│amount│rate
                   부풀림        │                펴기
            CouponEntity.toDomain│      CouponResponse.from
                                 │      (패턴 매칭, 누락 시 컴파일 에러)
```

- 부풀리는 입구는 `CouponBenefit.from(type, amount, rate)` 한곳.
- 펴는 출구는 각 경계(Entity, Response)가 패턴 매칭으로 직접.
- 그래서 "타입에 따라 의미 없는 0이 되는 필드"는 경계 안에만 존재하고,
  도메인에는 없다.

## 이 그래프를 지탱하는 판별 기준들

- **엔티티는 값을 알고, 값은 엔티티를 모른다.** 상대 없이 설명되는
  쪽(값)이 모르는 쪽이다.
- **패키지를 건널 땐 애그리거트가 아니라 값으로 건넌다.** (Grade,
  CouponBenefit, AppliedCoupon)
- **과거의 사실은 스냅샷으로 박제한다.** 살아있는 참조는 과거를 바꾼다.
- **메서드가 객체의 필드를 대부분 쓰면 객체를 통째로, 한두 개면 그것만
  넘긴다.**
- **클래스의 소속은 재료가 아니라 산출물이 정한다.** 무엇을 만들어
  누구에게 주는가.
- **정상적인 부재는 Optional 반환으로, 복구 불가능한 잘못은 예외로.**
  Optional은 반환 전용이고, null은 객체 내부 보관용으로만 쓴다.
