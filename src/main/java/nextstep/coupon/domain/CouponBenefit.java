package nextstep.coupon.domain;

/**
 * 쿠폰이 주는 혜택. 쿠폰 애그리거트와 달리 생명주기가 없는 불변 값이라
 * 다른 도메인(주문)이 주문 시점의 혜택을 값으로 보존할 수 있다.
 * 경계(DB, API)의 평평한 type·amount·rate를 도메인 값으로 부풀리는 입구는
 * {@link #from} 한곳뿐이고, 종류별 계산은 각 구현이 가진다.
 */
public sealed interface CouponBenefit {

    /**
     * 정액·정률 할인을 적용한 금액. 무료 배송 쿠폰은 금액을 바꾸지 않는다.
     * 할인은 주어진 금액까지만 적용된다 — 결과는 0원 미만으로 내려가지 않는다.
     */
    int applyDiscount(int total);

    default boolean isFreeShipping() {
        return false;
    }

    static CouponBenefit from(CouponType type, int amount, int rate, Integer discountLimit) {
        return switch (type) {
            case FIXED_AMOUNT -> new FixedAmountDiscount(amount);
            case FIXED_RATE -> discountLimit == null
                    ? new FixedRateDiscount(rate)
                    : new LimitedRateDiscount(rate, discountLimit);
            case FREE_SHIPPING -> new FreeShipping();
        };
    }

    record FixedAmountDiscount(int amount) implements CouponBenefit {
        public int applyDiscount(int total) {
            return Math.max(0, total - amount);
        }
    }

    record FixedRateDiscount(int rate) implements CouponBenefit {
        public int applyDiscount(int total) {
            return total - total * rate / 100;
        }
    }

    /** 정률 할인하되 할인액은 한도를 넘지 않는다. 원 단위 미만 버림은 정률과 같다. */
    record LimitedRateDiscount(int rate, int limit) implements CouponBenefit {
        public int applyDiscount(int total) {
            return total - Math.min(total * rate / 100, limit);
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