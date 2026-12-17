package nextstep.domain.coupon;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class CouponService {

    private final CouponRepository couponRepository;
    private final CouponReader couponReader;

    @Transactional
    public String register(String code, CouponType type, int amount, int rate) {
        return couponRepository.save(new Coupon(code, CouponBenefit.from(type, amount, rate))).getCode();
    }

    public Coupon find(String code) {
        return couponReader.read(code);
    }
}
