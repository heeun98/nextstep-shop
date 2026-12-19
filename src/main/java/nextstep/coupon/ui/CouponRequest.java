package nextstep.coupon.ui;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class CouponRequest {

    private String code;
    private int type;
    private int amount;
    private int rate;

    /** 할인 한도(원). 생략(null)하면 한도 없음 — 기존 쿠폰과 같다. */
    private Integer limit;
}
