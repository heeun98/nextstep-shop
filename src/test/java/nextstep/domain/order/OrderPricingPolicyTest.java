package nextstep.domain.order;

import nextstep.domain.common.BusinessRuleException;
import nextstep.domain.coupon.Coupon;
import nextstep.domain.coupon.CouponBenefit;
import nextstep.domain.member.Grade;
import nextstep.domain.member.Member;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Optional;

import static nextstep.fixture.CouponBuilder.aCoupon;
import static nextstep.fixture.MemberBuilder.aMember;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * 주문 금액 계산 규칙의 조합 테스트. 규칙들이 올바른 순서로 합쳐지는지 검증한다.
 * 배송비 판정의 세부 케이스는 ShippingFeePolicyTest에서, 등급 할인율은
 * GradeDiscountPolicyTest에서, 쿠폰 할인은 CouponBenefitTest에서 다룬다.
 */
class OrderPricingPolicyTest {

    private static final LocalDate 평일 = dateOn(DayOfWeek.MONDAY);
    private static final LocalDate 일요일 = dateOn(DayOfWeek.SUNDAY);

    private final OrderPricingPolicy pricingPolicy = new OrderPricingPolicy(new GradeDiscountPolicy(), new ShippingFeePolicy(), new SundayDiscountPolicy());

    @Test
    void 골드_회원은_상품_금액에서_5퍼센트_할인된다() {
        Member member = aMember().grade(Grade.GOLD).build();

        // 60,000 × 0.95 = 57,000. 50,000원 이상이라 배송비 없음
        assertThat(pricingPolicy.paymentTotalOf(orderOf(member, 60_000, null, 평일))).isEqualTo(57_000);
    }

    @Test
    void 배송비는_할인_전_합계가_아니라_할인_후_금액_기준으로_부과된다() {
        Member member = aMember().grade(Grade.GOLD).build();

        // 합계는 52,000원이지만 할인 후 49,400원이라 배송비 3,000원이 붙는다
        assertThat(pricingPolicy.paymentTotalOf(orderOf(member, 52_000, null, 평일))).isEqualTo(52_400);
    }

    @Test
    void VIP는_무료_배송_쿠폰을_사용할_수_없다() {
        Member member = aMember().grade(Grade.VIP).build();
        Coupon coupon = aCoupon().freeShipping().build();

        assertThatThrownBy(() -> pricingPolicy.paymentTotalOf(orderOf(member, 30_000, coupon, 평일)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("VIP 회원은 무료 배송 쿠폰을 사용할 수 없습니다.");
    }

    @Test
    void 일요일에는_1000원이_추가로_할인된다() {
        Member member = aMember().grade(Grade.GOLD).build();

        // 60,000 × 0.95 = 57,000. 일요일이라 1,000원 추가 할인
        assertThat(pricingPolicy.paymentTotalOf(orderOf(member, 60_000, null, 일요일))).isEqualTo(56_000);
    }

    /** 상품 합계가 원하는 금액이 되는 주문을 만든다. */
    private static Order orderOf(Member member, int itemTotal, Coupon coupon, LocalDate orderedAt) {
        OrderLines orderLines = new OrderLines(List.of(new OrderLine("티셔츠", itemTotal, 1)));
        return new Order(member.getGrade(), orderLines, Optional.ofNullable(coupon).map(CouponBenefit::from), orderedAt);
    }

    /** 원하는 요일의 날짜를 만든다. 날짜 자체는 의미 없다. */
    private static LocalDate dateOn(DayOfWeek dayOfWeek) {
        return LocalDate.of(2026, 1, 1).with(TemporalAdjusters.nextOrSame(dayOfWeek));
    }
}