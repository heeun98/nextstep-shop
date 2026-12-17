package nextstep.domain.coupon;

/**
 * 쿠폰이 주는 혜택. 쿠폰 애그리거트와 달리 생명주기가 없는 불변 값이라
 * 다른 도메인(주문)이 주문 시점의 혜택을 값으로 보존할 수 있다.
 * 타입 분기는 {@link #from} 한곳에만 두고, 종류별 계산은 각 구현이 가진다.
 */
public sealed interface CouponBenefit {

    /** 정액·정률 할인을 적용한 금액. 무료 배송 쿠폰은 금액을 바꾸지 않는다. */
    int applyDiscount(int total);

    default boolean isFreeShipping() {
        return false;
    }

    static CouponBenefit from(Coupon coupon) {
        return switch (coupon.getType()) {
            case FIXED_AMOUNT -> new FixedAmountDiscount(coupon.getAmount());
            case FIXED_RATE -> new FixedRateDiscount(coupon.getRate());
            case FREE_SHIPPING -> new FreeShipping();
        };
    }

    record FixedAmountDiscount(int amount) implements CouponBenefit {
        public int applyDiscount(int total) {
            return total - amount;
        }
    }

    record FixedRateDiscount(int rate) implements CouponBenefit {
        public int applyDiscount(int total) {
            return total - total * rate / 100;
        }
    }

    record FreeShipping() implements CouponBenefit {
        public int applyDiscount(int total) {
            return total;
        }

        public boolean isFreeShipping() {
            return true;
        }
    }
}
