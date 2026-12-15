package nextstep.domain.coupon;

import lombok.RequiredArgsConstructor;
import nextstep.domain.common.BusinessRuleException;
import org.springframework.stereotype.Component;

/** 쿠폰 조회 구현체. 부재 처리 규칙(없으면 예외)을 한곳에 소유한다. */
@Component
@RequiredArgsConstructor
public class CouponReader {

    private final CouponRepository couponRepository;

    public Coupon read(String code) {
        return couponRepository.findByCode(code)
                .orElseThrow(() -> new BusinessRuleException("존재하지 않는 쿠폰입니다: " + code));
    }
}
