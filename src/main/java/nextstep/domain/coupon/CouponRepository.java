package nextstep.domain.coupon;

import java.util.Optional;

/** 쿠폰 저장소 포트. 구현은 infrastructure가 담당한다. */
public interface CouponRepository {

    Optional<Coupon> findByCode(String code);

    Coupon save(Coupon coupon);
}