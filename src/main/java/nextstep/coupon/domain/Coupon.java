package nextstep.coupon.domain;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Coupon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code;

    @Enumerated(EnumType.STRING)
    private CouponType type;

    private int amount;

    private int rate;

    public Coupon(String code, CouponType type, int amount, int rate) {
        this.code = code;
        this.type = type;
        this.amount = amount;
        this.rate = rate;
    }

    public boolean isFreeShipping() {
        return type == CouponType.FREE_SHIPPING;
    }

    /** 정액·정률 할인을 적용한 금액. 무료 배송 쿠폰은 금액을 바꾸지 않는다. */
    public int applyDiscount(int total) {
        if (type == CouponType.FIXED_AMOUNT) return total - amount;
        if (type == CouponType.FIXED_RATE) return total - total * rate / 100;
        return total;
    }

    /** 무료 배송 적용 여부. 상품 합계가 10,000원 미만이면 적용하지 않는다. */
    public boolean qualifiesFreeShipping(int itemTotal) {
        return isFreeShipping() && itemTotal >= 10000;
    }
}