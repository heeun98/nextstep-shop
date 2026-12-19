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
import javax.persistence.Table;

/**
 * 쿠폰. 도메인 모델이 영속성 모델을 겸한다 — 필드는 테이블의 평평한
 * 모양을 따르고, 종류별 다형성은 {@link #benefit()}가 제공한다.
 */
@Entity
@Table(name = "coupon")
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

    /** 할인 한도(원). null이면 한도 없음 — 기존 쿠폰과 같다. */
    private Integer discountLimit;

    public Coupon(String code, CouponType type, int amount, int rate) {
        this(code, type, amount, rate, null);
    }

    public Coupon(String code, CouponType type, int amount, int rate, Integer discountLimit) {
        this.code = code;
        this.type = type;
        this.amount = amount;
        this.rate = rate;
        this.discountLimit = discountLimit;
    }

    /** 이 쿠폰이 주는 혜택. 종류별 계산은 sealed 구현이 가진다. */
    public CouponBenefit benefit() {
        return CouponBenefit.from(type, amount, rate);
    }
}
