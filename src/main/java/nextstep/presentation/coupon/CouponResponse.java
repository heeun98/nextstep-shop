package nextstep.presentation.coupon;

import lombok.AllArgsConstructor;
import lombok.Getter;
import nextstep.domain.coupon.Coupon;
import nextstep.domain.coupon.CouponBenefit;
import nextstep.domain.coupon.CouponType;

@Getter
@AllArgsConstructor
public class CouponResponse {

    private Long id;
    private String code;
    private int type;
    private int amount;
    private int rate;

    /** 도메인의 혜택 값을 API의 평평한 type·amount·rate 필드로 편다. */
    public static CouponResponse from(Coupon coupon) {
        return switch (coupon.getBenefit()) {
            case CouponBenefit.FixedAmountDiscount discount ->
                    new CouponResponse(coupon.getId(), coupon.getCode(), CouponType.FIXED_AMOUNT.getCode(), discount.amount(), 0);
            case CouponBenefit.FixedRateDiscount discount ->
                    new CouponResponse(coupon.getId(), coupon.getCode(), CouponType.FIXED_RATE.getCode(), 0, discount.rate());
            case CouponBenefit.FreeShipping ignored ->
                    new CouponResponse(coupon.getId(), coupon.getCode(), CouponType.FREE_SHIPPING.getCode(), 0, 0);
        };
    }
}