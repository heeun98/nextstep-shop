package nextstep.domain.order;

import nextstep.domain.coupon.Coupon;
import nextstep.domain.coupon.CouponType;

/** 주문에 적용한 쿠폰. 주문 시점의 쿠폰 정보를 값으로 보존하는 불변 값 객체. */
public class OrderCoupon {

    private final CouponType type;
    private final int amount;
    private final int rate;

    public OrderCoupon(CouponType type, int amount, int rate) {
        this.type = type;
        this.amount = amount;
        this.rate = rate;
    }

    /** 쿠폰의 주문 시점 스냅샷을 만든다. */
    public static OrderCoupon from(Coupon coupon) {
        return new OrderCoupon(coupon.getType(), coupon.getAmount(), coupon.getRate());
    }

    public boolean isFreeShipping() {
        return type == CouponType.FREE_SHIPPING;
    }

    /** 정액·정률 할인을 적용한 금액. 무료 배송 쿠폰은 금액을 바꾸지 않는다. */
    public int applyDiscount(int total) {
        if (type == CouponType.FIXED_AMOUNT) return total - amount;
        if (type == CouponType.FIXED_RATE) return total - total * rate / 100;
        return total;
    }

    /** 무료 배송 적용 여부. 상품 합계가 10,000원 미만이면 적용하지 않는다. */
    public boolean qualifiesFreeShipping(int itemTotal) {
        return isFreeShipping() && itemTotal >= 10000;
    }
}
