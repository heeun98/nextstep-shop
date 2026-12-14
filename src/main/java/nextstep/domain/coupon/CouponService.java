package nextstep.domain.coupon;

import lombok.RequiredArgsConstructor;
import nextstep.domain.coupon.Coupon;
import nextstep.domain.coupon.CouponType;
import nextstep.infrastructure.coupon.CouponRepository;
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
        return couponRepository.findByCode(code);
    }
}
