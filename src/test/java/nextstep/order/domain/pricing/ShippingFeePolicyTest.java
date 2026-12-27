package nextstep.order.domain.pricing;

import nextstep.member.domain.Grade;
import nextstep.order.domain.AppliedCoupon;
import nextstep.order.domain.Money;
import nextstep.order.domain.Order;
import nextstep.order.domain.OrderLine;
import nextstep.order.domain.OrderLines;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static nextstep.fixture.CouponBuilder.aCoupon;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * 배송비 규칙 테스트. 금액 계산 전체를 거치지 않고 배송비 판정만 격리해 검증한다.
 */
class ShippingFeePolicyTest {

    private final ShippingFeePolicy shippingFeePolicy = new ShippingFeePolicy();

    @Test
    void 할인된_상품_금액이_5만원_미만이면_배송비_3000원이_붙는다() {
        Order order = orderOf(Grade.NORMAL, 30_000, null);

        assertThat(shippingFeePolicy.fee(order, new Money(30_000))).isEqualTo(new Money(3_000));
    }

    @Test
    void 할인된_상품_금액이_정확히_5만원이면_배송비가_없다() {
        Order order = orderOf(Grade.NORMAL, 50_000, null);

        assertThat(shippingFeePolicy.fee(order, new Money(50_000))).isEqualTo(Money.ZERO);
    }

    @Test
    void VIP는_5만원_미만이어도_배송비가_없다() {
        Order order = orderOf(Grade.VIP, 30_000, null);

        assertThat(shippingFeePolicy.fee(order, new Money(30_000))).isEqualTo(Money.ZERO);
    }

    @Test
    void 무료_배송_쿠폰이_있으면_5만원_미만이어도_배송비가_없다() {
        Order order = orderOf(Grade.NORMAL, 30_000, aCoupon().freeShipping().buildApplied());

        assertThat(shippingFeePolicy.fee(order, new Money(30_000))).isEqualTo(Money.ZERO);
    }

    @Test
    void 상품_합계가_1만원_미만이면_무료_배송_쿠폰이_적용되지_않는다() {
        Order order = orderOf(Grade.NORMAL, 9_999, aCoupon().freeShipping().buildApplied());

        assertThat(shippingFeePolicy.fee(order, new Money(9_999))).isEqualTo(new Money(3_000));
    }

    @Test
    void 상품_합계가_정확히_1만원이면_무료_배송_쿠폰이_적용된다() {
        Order order = orderOf(Grade.NORMAL, 10_000, aCoupon().freeShipping().buildApplied());

        assertThat(shippingFeePolicy.fee(order, new Money(10_000))).isEqualTo(Money.ZERO);
    }

    @Test
    void 배송비_부과는_할인_전_합계가_아니라_할인된_금액_기준이다() {
        // 상품 합계는 52,000원이지만 할인 후 49,400원이라 배송비가 붙는다
        Order order = orderOf(Grade.GOLD, 52_000, null);

        assertThat(shippingFeePolicy.fee(order, new Money(49_400))).isEqualTo(new Money(3_000));
    }

    /** 상품 합계가 원하는 금액이 되는 주문을 만든다. 날짜는 배송비 판정과 무관하다. */
    private static Order orderOf(Grade grade, int itemTotal, AppliedCoupon coupon) {
        OrderLines orderLines = new OrderLines(List.of(new OrderLine("티셔츠", itemTotal, 1)));
        return new Order(grade, orderLines, coupon, LocalDate.of(2026, 1, 1));
    }
}