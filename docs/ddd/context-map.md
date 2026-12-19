# 컨텍스트 맵

리팩토링으로 컨텍스트 간 관계가 바뀌면 **반드시 이 파일을 갱신**한다.

## 다이어그램

U = 업스트림(제공자), D = 다운스트림(소비자). order가 모든 관계의 D다.

```mermaid
flowchart LR
  Member[member 컨텍스트] -- "U→D / Customer-Supplier / 동기 Facade" --> Order[order 컨텍스트]
  Product[product 컨텍스트] -- "U→D / Customer-Supplier / 동기 Facade" --> Order
  Coupon[coupon 컨텍스트] -- "U→D / Customer-Supplier + 주문측 ACL / 동기 Facade" --> Order
  Order -. "OrderPlaced 이벤트 / 비동기" .-> Notify[order 내부 알림 리스너]
```

## 관계별 상세

### member → order (U→D)

- **패턴**: Customer-Supplier. order가 고객으로서 필요한 것을 요구하고,
  member는 api/ 패키지(Facade + DTO)로 공급한다.
- **통신**: 동기. 주문 성립에 회원 확인이 필수 조건이라 비동기로 할 수 없다.
- **주고받는 데이터**: memberId(요청) → 회원 정보 DTO(등급, 카드번호,
  이메일). order는 받은 즉시 등급을 스냅샷으로 박제하고 Member를 들고
  있지 않는다.

### product → order (U→D)

- **패턴**: Customer-Supplier.
- **통신**: 동기. 재고 차감은 주문 성립의 필수 조건(재고 부족 = 주문 거부)
  이라 이벤트로 미루지 않는다. ※ "한 트랜잭션 한 애그리거트" 규칙을
  의도적으로 완화한 지점 — ADR로 기록할 것.
- **주고받는 데이터**: productId 목록 + 수량(요청) → 주문 시점 상품
  정보(이름, 가격) DTO. 재고 차감 명령 포함.

### coupon → order (U→D)

- **패턴**: Customer-Supplier + **order측 ACL**. `CouponApplier`가 ACL
  역할이다 — coupon의 모델(Coupon, CouponBenefit)을 order의 언어
  (`AppliedCoupon`)로 번역하고, coupon의 변화가 order 내부로 번지는 것을
  이 한 클래스에서 흡수한다.
- **통신**: 동기. 쿠폰 자격 검증은 결제 전에 끝나야 한다.
- **주고받는 데이터**: couponCode + 등급(요청) → 쿠폰 코드와 혜택 DTO.
  없는 쿠폰·자격 미달은 예외.

### order → 알림 (내부 비동기)

- **패턴**: 도메인 이벤트. 컨텍스트 간이 아니라 order 안에서 트랜잭션과
  부수 효과를 가르는 용도다.
- **통신**: `OrderPlaced` 이벤트 발행 → `@TransactionalEventListener`
  (AFTER_COMMIT)가 메일 발송. 메일은 주문 성립의 조건이 아니므로
  트랜잭션 밖으로 뺀다. 실패해도 주문은 유효하다.
- **이벤트 필드**: memberEmail, paymentTotal (필요 최소한만).

### 결제 (관계 아님)

PaymentClient는 외부 PG 연동 포트로 order 내부(infrastructure)에 둔다.
결제 성공이 주문 성립의 조건이라 동기 호출 유지.

## 금지 사항 (경계 규칙)

- 다른 컨텍스트의 `domain/`, `infrastructure/`를 import하지 않는다.
  오직 `api/`만. (ArchUnit 테스트로 강제 예정)
- 다른 컨텍스트의 테이블과 JOIN하지 않는다. ID는 값으로만 보관한다.
