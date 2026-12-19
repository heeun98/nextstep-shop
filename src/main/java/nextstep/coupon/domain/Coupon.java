package nextstep.coupon.domain;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import nextstep.common.BusinessRuleException;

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
        validateLimitedRate(rate, discountLimit);
        this.code = code;
        this.type = type;
        this.amount = amount;
        this.rate = rate;
        this.discountLimit = discountLimit;
    }

    /** 한도 없는 기존 쿠폰 등록에는 적용하지 않는다 — 소급 금지 (decision-log 2026-12-20). */
    private static void validateLimitedRate(int rate, Integer discountLimit) {
        if (discountLimit == null) {
            return;
        }
        if (rate < 1 || rate > 100) {
            throw new BusinessRuleException("할인 한도 정률 쿠폰의 할인율은 1 이상 100 이하여야 합니다.");
        }
        if (discountLimit < 1) {
            throw new BusinessRuleException("할인 한도는 1원 이상이어야 합니다.");
        }
    }

    /** 이 쿠폰이 주는 혜택. 종류별 계산은 sealed 구현이 가진다. */
    public CouponBenefit benefit() {
        return CouponBenefit.from(type, amount, rate, discountLimit);
    }
}
