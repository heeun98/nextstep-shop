package nextstep.infrastructure.coupon;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import nextstep.domain.coupon.Coupon;
import nextstep.domain.coupon.CouponBenefit;
import nextstep.domain.coupon.CouponType;

import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

/** 쿠폰 영속성 모델. coupon 테이블과의 매핑만 담당한다. */
@Entity
@Table(name = "coupon")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CouponEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code;

    @Enumerated(EnumType.STRING)
    private CouponType type;

    private int amount;

    private int rate;

    private CouponEntity(Long id, String code, CouponType type, int amount, int rate) {
        this.id = id;
        this.code = code;
        this.type = type;
        this.amount = amount;
        this.rate = rate;
    }

    /** 도메인의 혜택 값을 테이블의 평평한 type·amount·rate 컬럼으로 편다. */
    static CouponEntity from(Coupon coupon) {
        return switch (coupon.getBenefit()) {
            case CouponBenefit.FixedAmountDiscount discount ->
                    new CouponEntity(coupon.getId(), coupon.getCode(), CouponType.FIXED_AMOUNT, discount.amount(), 0);
            case CouponBenefit.FixedRateDiscount discount ->
                    new CouponEntity(coupon.getId(), coupon.getCode(), CouponType.FIXED_RATE, 0, discount.rate());
            case CouponBenefit.FreeShipping ignored ->
                    new CouponEntity(coupon.getId(), coupon.getCode(), CouponType.FREE_SHIPPING, 0, 0);
        };
    }

    Coupon toDomain() {
        return new Coupon(id, code, CouponBenefit.from(type, amount, rate));
    }
}
