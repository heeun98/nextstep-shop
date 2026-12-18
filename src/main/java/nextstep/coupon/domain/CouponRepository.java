package nextstep.coupon.domain;

import org.springframework.data.repository.Repository;

import java.util.Optional;

/** 쿠폰 저장소. 필요한 메서드만 선언하고 구현은 Spring Data JPA가 만든다. */
public interface CouponRepository extends Repository<Coupon, Long> {

    Optional<Coupon> findByCode(String code);

    Coupon save(Coupon coupon);
}
