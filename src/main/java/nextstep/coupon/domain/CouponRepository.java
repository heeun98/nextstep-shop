package nextstep.coupon.domain;

import java.util.Optional;

/** 도메인이 소유한 쿠폰 저장소 포트. 구현은 infra의 Spring Data JPA 어댑터가 제공한다. */
public interface CouponRepository {

    Optional<Coupon> findByCode(String code);

    Coupon save(Coupon coupon);
}
