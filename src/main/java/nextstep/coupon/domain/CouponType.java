package nextstep.coupon.domain;

import java.util.Arrays;

/** 쿠폰 종류. DB와 API에서는 숫자 코드로 표현한다. */
public enum CouponType {

    FIXED_AMOUNT(1),    // 정액 할인
    FIXED_RATE(2),      // 정률 할인
    FREE_SHIPPING(3);   // 무료 배송

    private final int code;

    CouponType(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }

    public static CouponType from(int code) {
        return Arrays.stream(values())
                .filter(type -> type.code == code)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("알 수 없는 쿠폰 종류: " + code));
    }
}