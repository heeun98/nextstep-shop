package nextstep.fake;

import nextstep.coupon.domain.Coupon;
import nextstep.coupon.domain.CouponRepository;

import java.util.Optional;

public class FakeCouponRepository extends FakeRepository<Coupon> implements CouponRepository {

    @Override
    public Optional<Coupon> findByCode(String code) {
        return findAllBy(coupon -> coupon.getCode().equals(code)).stream()
                .findFirst();
    }

    @Override
    public Coupon save(Coupon coupon) {
        return saveWithId(coupon);
    }
}
