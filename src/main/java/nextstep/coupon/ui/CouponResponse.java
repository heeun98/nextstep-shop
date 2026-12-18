package nextstep.coupon.ui;

import nextstep.coupon.domain.Coupon;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CouponResponse {

    private Long id;
    private String code;
    private int type;
    private int amount;
    private int rate;

    public static CouponResponse from(Coupon coupon) {
        return new CouponResponse(coupon.getId(), coupon.getCode(), coupon.getType().getCode(), coupon.getAmount(), coupon.getRate());
    }
}
