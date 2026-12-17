package nextstep.domain.coupon;

import nextstep.domain.common.BusinessRuleException;
import nextstep.domain.member.Grade;
import org.springframework.stereotype.Component;

/**
 * 쿠폰 사용 조건. 누가 이 쿠폰을 쓸 수 있는지는 쿠폰 도메인의 지식이다.
 * 회원 애그리거트가 아니라 등급(값)만 받아 판단한다.
 */
@Component
public class CouponUsagePolicy {

    public void validate(Grade grade, Coupon coupon) {
        if (coupon.getBenefit().isFreeShipping() && grade.isVip()) {
            throw new BusinessRuleException("VIP 회원은 무료 배송 쿠폰을 사용할 수 없습니다.");
        }
    }
}