package nextstep.domain.order;

import lombok.RequiredArgsConstructor;
import nextstep.domain.coupon.Coupon;
import nextstep.domain.coupon.CouponReader;
import nextstep.domain.coupon.CouponUsagePolicy;
import nextstep.domain.member.Grade;
import org.springframework.stereotype.Component;

import java.util.Optional;

/** 쿠폰 코드를 주문에 적용한다. 쿠폰을 읽고, 사용 조건을 확인하고, 적용쿠폰을 만든다. */
@Component
@RequiredArgsConstructor
public class CouponApplier {

    private final CouponReader couponReader;
    private final CouponUsagePolicy couponUsagePolicy;

    public Optional<AppliedCoupon> apply(Grade grade, String couponCode) {
        if (couponCode == null) {
            return Optional.empty();
        }
        Coupon coupon = couponReader.read(couponCode);
        couponUsagePolicy.validate(grade, coupon);
        return Optional.of(new AppliedCoupon(coupon.getCode(), coupon.getBenefit()));
    }
}