package nextstep.infrastructure.coupon;

import org.springframework.data.jpa.repository.JpaRepository;

interface CouponJpaRepository extends JpaRepository<CouponEntity, Long> {

    CouponEntity findByCode(String code);
}
