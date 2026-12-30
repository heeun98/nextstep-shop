package nextstep.order.domain.pricing;

import nextstep.member.domain.Grade;
import nextstep.member.domain.Member;
import nextstep.order.domain.AppliedCoupon;
import nextstep.order.domain.Money;
import nextstep.order.domain.Order;
import nextstep.order.domain.OrderLine;
import nextstep.order.domain.OrderLines;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

import static nextstep.fixture.CouponBuilder.aCoupon;
import static nextstep.fixture.MemberBuilder.aMember;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * 주문 금액 계산 규칙의 조합 테스트. 규칙들이 올바른 순서로 합쳐지는지 검증한다.
 * 배송비 판정의 세부 케이스는 ShippingFeePolicyTest에서, 등급 할인율은
 * GradeDiscountPolicyTest에서, 쿠폰 할인은 CouponBenefitTest에서,
 * 쿠폰 사용 자격은 CouponUsagePolicyTest에서 다룬다.
 */
class OrderPricingPolicyTest {

    private static final LocalDate 평일 = dateOn(DayOfWeek.MONDAY);
    private static final LocalDate 일요일 = dateOn(DayOfWeek.SUNDAY);

    private final OrderPricingPolicy pricingPolicy = new OrderPricingPolicy(new GradeDiscountPolicy(), new ShippingFeePolicy(), new SundayDiscountPolicy());

    @Test
    void 골드_회원은_상품_금액에서_5퍼센트_할인된다() {
        Member member = aMember().grade(Grade.GOLD).build();

        // 60,000 × 0.95 = 57,000. 50,000원 이상이라 배송비 없음
        assertThat(paymentTotalOf(orderOf(member, 60_000, null, 평일))).isEqualTo(new Money(57_000));
    }

    @Test
    void 배송비는_할인_전_합계가_아니라_할인_후_금액_기준으로_부과된다() {
        Member member = aMember().grade(Grade.GOLD).build();

        // 합계는 52,000원이지만 할인 후 49,400원이라 배송비 3,000원이 붙는다
        assertThat(paymentTotalOf(orderOf(member, 52_000, null, 평일))).isEqualTo(new Money(52_400));
    }

    @Test
    void 일요일에는_1000원이_추가로_할인된다() {
        Member member = aMember().grade(Grade.GOLD).build();

        // 60,000 × 0.95 = 57,000. 일요일이라 1,000원 추가 할인
        assertThat(paymentTotalOf(orderOf(member, 60_000, null, 일요일))).isEqualTo(new Money(56_000));
    }

    @Test
    void 쿠폰_할인이_상품_금액보다_크면_상품_금액까지만_할인된다() {
        Member vip = aMember().grade(Grade.VIP).build();

        // 10,000 × 0.9 = 9,000을 20,000원 쿠폰이 전부 할인. VIP라 배송비 없음
        assertThat(paymentTotalOf(orderOf(vip, 10_000, 정액_쿠폰(20_000), 평일))).isEqualTo(new Money(0));
    }

    @Test
    void 쿠폰_할인이_상품_금액보다_커도_배송비는_그대로_부과된다() {
        Member member = aMember().grade(Grade.NORMAL).build();

        // 할인된 상품 금액 0원 + 배송비 3,000원
        assertThat(paymentTotalOf(orderOf(member, 10_000, 정액_쿠폰(20_000), 평일))).isEqualTo(new Money(3_000));
    }

    @Test
    void 일요일_할인을_적용해도_결제_금액은_0원_미만이_되지_않는다() {
        Member vip = aMember().grade(Grade.VIP).build();

        // 할인된 상품 금액 0원, 배송비 없음, 일요일 할인 1,000원 → 0원 미만이 되지 않는다
        assertThat(paymentTotalOf(orderOf(vip, 10_000, 정액_쿠폰(20_000), 일요일))).isEqualTo(new Money(0));
    }

    @Test
    void 쿠폰_할인이_상품_금액보다_큰_일요일_주문은_배송비에서_일요일_할인만_빠진다() {
        Member member = aMember().grade(Grade.NORMAL).build();

        // 할인된 상품 금액 0원 + 배송비 3,000원 - 일요일 할인 1,000원
        assertThat(paymentTotalOf(orderOf(member, 10_000, 정액_쿠폰(20_000), 일요일))).isEqualTo(new Money(2_000));
    }

    private Money paymentTotalOf(Order order) {
        return pricingPolicy.priceOf(order).paymentTotal();
    }

    /** 원하는 할인 금액의 정액 쿠폰 적용 기록을 만든다. */
    private static AppliedCoupon 정액_쿠폰(int amount) {
        return new AppliedCoupon("COUPON", aCoupon().fixedAmount(amount).buildBenefit());
    }

    /** 상품 합계가 원하는 금액이 되는 주문을 만든다. */
    private static Order orderOf(Member member, int itemTotal, AppliedCoupon coupon, LocalDate orderedAt) {
        OrderLines orderLines = new OrderLines(List.of(new OrderLine("티셔츠", itemTotal, 1)));
        return new Order(member.getGrade(), orderLines, coupon, orderedAt);
    }

    /** 원하는 요일의 날짜를 만든다. 날짜 자체는 의미 없다. */
    private static LocalDate dateOn(DayOfWeek dayOfWeek) {
        return LocalDate.of(2026, 1, 1).with(TemporalAdjusters.nextOrSame(dayOfWeek));
    }
}