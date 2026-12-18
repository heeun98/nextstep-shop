package nextstep.order.domain;

import nextstep.coupon.domain.CouponBenefit;

/** 주문에 적용한 쿠폰의 기록. 어떤 쿠폰이었는지(code)와 그 혜택을 주문 시점의 값으로 보존한다. */
public record AppliedCoupon(String couponCode, CouponBenefit benefit) {
}