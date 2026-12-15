package nextstep.domain.order;

import nextstep.domain.common.BusinessRuleException;
import nextstep.domain.coupon.Coupon;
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
 * 주문 금액 계산 규칙 테스트. 리포지토리나 시계 없이 값만 넣어 검증한다.
 */
class OrderPricingPolicyTest {

    private static final LocalDate 평일 = dateOn(DayOfWeek.MONDAY);
    private static final LocalDate 일요일 = dateOn(DayOfWeek.SUNDAY);

    private final OrderPricingPolicy pricingPolicy = new OrderPricingPolicy(new GradeDiscountPolicy());

    @Test
    void 골드_회원은_상품_금액에서_5퍼센트_할인된다() {
        Member member = aMember().grade(Grade.GOLD).build();

        // 60,000 × 0.95 = 57,000. 50,000원 이상이라 배송비 없음
        assertThat(pricingPolicy.paymentTotalOf(orderOf(member, 60_000, null, 평일))).isEqualTo(57_000);
    }

    @Test
    void 할인_후_금액이_5만원_미만이면_배송비_3000원이_붙는다() {
        Member member = aMember().grade(Grade.NORMAL).build();

        assertThat(pricingPolicy.paymentTotalOf(orderOf(member, 30_000, null, 평일))).isEqualTo(33_000);
    }

    @Test
    void 할인_후_금액이_정확히_5만원이면_배송비가_없다() {
        Member member = aMember().grade(Grade.NORMAL).build();

        assertThat(pricingPolicy.paymentTotalOf(orderOf(member, 50_000, null, 평일))).isEqualTo(50_000);
    }

    @Test
    void VIP는_5만원_미만이어도_배송비가_없다() {
        Member member = aMember().grade(Grade.VIP).build();

        // 30,000 × 0.9 = 27,000. VIP라 배송비 면제
        assertThat(pricingPolicy.paymentTotalOf(orderOf(member, 30_000, null, 평일))).isEqualTo(27_000);
    }

    @Test
    void 무료_배송_쿠폰을_쓰면_5만원_미만이어도_배송비가_없다() {
        Member member = aMember().grade(Grade.NORMAL).build();
        Coupon coupon = aCoupon().freeShipping().build();

        assertThat(pricingPolicy.paymentTotalOf(orderOf(member, 30_000, coupon, 평일))).isEqualTo(30_000);
    }

    @Test
    void 상품_합계가_1만원_미만이면_무료_배송_쿠폰이_적용되지_않는다() {
        Member member = aMember().grade(Grade.NORMAL).build();
        Coupon coupon = aCoupon().freeShipping().build();

        // 쿠폰 미적용이라 배송비 3,000원 부과
        assertThat(pricingPolicy.paymentTotalOf(orderOf(member, 9_000, coupon, 평일))).isEqualTo(12_000);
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
        return new Order(member.getGrade(), orderLines, Optional.ofNullable(coupon).map(OrderCoupon::from), orderedAt);
    }

    /** 원하는 요일의 날짜를 만든다. 날짜 자체는 의미 없다. */
    private static LocalDate dateOn(DayOfWeek dayOfWeek) {
        return LocalDate.of(2026, 1, 1).with(TemporalAdjusters.nextOrSame(dayOfWeek));
    }
}
