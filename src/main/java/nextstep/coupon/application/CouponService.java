package nextstep.coupon.application;

import lombok.RequiredArgsConstructor;
import nextstep.common.BusinessRuleException;
import nextstep.coupon.domain.Coupon;
import nextstep.coupon.domain.CouponRepository;
import nextstep.coupon.domain.CouponType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class CouponService {

    private final CouponRepository couponRepository;

    @Transactional
    public String register(String code, CouponType type, int amount, int rate) {
        return couponRepository.save(new Coupon(code, type, amount, rate)).getCode();
    }

    public Coupon find(String code) {
        return couponRepository.findByCode(code)
                .orElseThrow(() -> new BusinessRuleException("존재하지 않는 쿠폰입니다: " + code));
    }
}
