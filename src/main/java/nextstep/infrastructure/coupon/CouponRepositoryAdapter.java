package nextstep.infrastructure.coupon;

import lombok.RequiredArgsConstructor;
import nextstep.domain.coupon.Coupon;
import nextstep.domain.coupon.CouponRepository;
import org.springframework.stereotype.Repository;

/** CouponRepository 포트의 JPA 구현. 도메인 모델과 영속성 모델을 오가며 변환한다. */
@Repository
@RequiredArgsConstructor
public class CouponRepositoryAdapter implements CouponRepository {

    private final CouponJpaRepository couponJpaRepository;

    @Override
    public Coupon findByCode(String code) {
        CouponEntity entity = couponJpaRepository.findByCode(code);
        return entity == null ? null : entity.toDomain();
    }

    @Override
    public Coupon save(Coupon coupon) {
        return couponJpaRepository.save(CouponEntity.from(coupon)).toDomain();
    }
}
