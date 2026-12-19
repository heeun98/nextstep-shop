package nextstep.coupon.application;

import lombok.RequiredArgsConstructor;
import nextstep.common.BusinessRuleException;
import nextstep.coupon.domain.Coupon;
import nextstep.coupon.domain.CouponRepository;
import nextstep.coupon.domain.CouponType;
import nextstep.coupon.domain.CouponUsagePolicy;
import nextstep.member.domain.Grade;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class CouponService {

    private final CouponRepository couponRepository;
    private final CouponUsagePolicy couponUsagePolicy;

    @Transactional
    public String register(String code, CouponType type, int amount, int rate, Integer discountLimit) {
        return couponRepository.save(new Coupon(code, type, amount, rate, discountLimit)).getCode();
    }

    public Coupon find(String code) {
        return couponRepository.findByCode(code)
                .orElseThrow(() -> new BusinessRuleException("존재하지 않는 쿠폰입니다: " + code));
    }

    /** 사용 가능한 쿠폰을 돌려준다. 없거나 사용 조건에 맞지 않으면 예외를 던진다. */
    public Coupon findUsable(Grade grade, String code) {
        Coupon coupon = find(code);
        couponUsagePolicy.validate(grade, coupon);
        return coupon;
    }
}
