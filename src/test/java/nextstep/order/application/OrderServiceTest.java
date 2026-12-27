package nextstep.order.application;

import nextstep.order.domain.pricing.GradeDiscountPolicy;
import nextstep.order.domain.pricing.OrderPricingPolicy;
import nextstep.order.domain.pricing.PointEarningPolicy;
import nextstep.order.domain.pricing.PointUsagePolicy;
import nextstep.order.domain.pricing.ShippingFeePolicy;
import nextstep.order.domain.pricing.SundayDiscountPolicy;

import nextstep.common.BusinessRuleException;
import nextstep.coupon.application.CouponService;
import nextstep.coupon.domain.CouponUsagePolicy;
import nextstep.member.domain.Grade;
import nextstep.member.domain.Point;
import nextstep.member.domain.Member;
import nextstep.member.application.MemberService;
import nextstep.product.domain.Product;
import nextstep.product.application.ProductService;
import nextstep.fake.FakeCouponRepository;
import nextstep.fake.FakeEmailSender;
import nextstep.fake.FakeMemberRepository;
import nextstep.fake.FakePaymentClient;
import nextstep.fake.FakeProductRepository;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

import static nextstep.fixture.CouponBuilder.aCoupon;
import static nextstep.fixture.MemberBuilder.aMember;
import static nextstep.fixture.ProductBuilder.aProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * 주문 흐름(조회 → 금액 계산 → 재고 차감 → 결제 → 메일)을 검증한다.
 * 금액 계산 규칙의 세부 케이스는 OrderPricingPolicyTest에서 다룬다.
 */
class OrderServiceTest {

    private final FakeMemberRepository memberRepository = new FakeMemberRepository();
    private final FakeProductRepository productRepository = new FakeProductRepository();
    private final FakeCouponRepository couponRepository = new FakeCouponRepository();
    private final FakePaymentClient paymentClient = new FakePaymentClient();
    private final FakeEmailSender emailSender = new FakeEmailSender();
    private final OrderPricingPolicy orderPricingPolicy = new OrderPricingPolicy(new GradeDiscountPolicy(), new ShippingFeePolicy(), new SundayDiscountPolicy());
    // 평일로 고정한 시계. 일요일 할인 분기를 타지 않는다.
    private final OrderService orderService = orderServiceOn(DayOfWeek.MONDAY);

    @Test
    void 주문하면_할인이_적용된_금액으로_결제하고_완료_메일을_보낸다() {
        // given
        Member member = memberRepository.save(aMember().grade(Grade.GOLD).build());
        Product product = productRepository.save(aProduct().name("코트").price(60_000).build());

        // when
        OrderResult result = orderService.order(command(member.getId(), List.of(product.getId()), List.of(1), null));

        // then
        // 60,000 × 0.95 = 57,000. 50,000원 이상이라 배송비 없음
        assertThat(result.total()).isEqualTo(57_000);
        assertThat(paymentClient.payRequests())
                .containsExactly(new FakePaymentClient.PayRequest(member.getCardNo(), 57_000));
        assertThat(emailSender.sendRequests())
                .containsExactly(new FakeEmailSender.SendRequest(member.getEmail(), "주문 완료: 57000"));
    }

    @Test
    void 주문하면_배송비를_뺀_결제_금액의_적립률만큼_포인트가_적립된다() {
        // given
        Member member = memberRepository.save(aMember().build());  // 일반 등급, 적립률 1%
        Product product = productRepository.save(aProduct().name("코트").price(30_000).build());

        // when
        OrderResult result = orderService.order(command(member.getId(), List.of(product.getId()), List.of(1), null));

        // then
        // 결제 33,000(배송비 3,000 포함) − 배송비 3,000 = 적립 대상 30,000 × 1% = 300
        assertThat(result.earnedPoints()).isEqualTo(300);
        assertThat(member.points()).isEqualTo(new Point(300));
    }

    @Test
    void 포인트를_사용하면_계산_순서_마지막에_차감되고_차감된_금액으로_결제한다() {
        // given
        Member member = memberRepository.save(aMember().grade(Grade.GOLD).build());
        member.earn(new Point(10_000));
        Product product = productRepository.save(aProduct().name("코트").price(60_000).build());

        // when
        OrderResult result = orderService.order(command(member.getId(), List.of(product.getId()), List.of(1), null, 5_000));

        // then
        // 60,000 × 0.95 = 57,000 (배송비 없음) − 5,000 = 52,000, 적립 52,000 × 2% = 1,040
        assertThat(result.total()).isEqualTo(52_000);
        assertThat(result.usedPoints()).isEqualTo(5_000);
        assertThat(result.earnedPoints()).isEqualTo(1_040);
        assertThat(member.points()).isEqualTo(new Point(6_040));
        assertThat(paymentClient.payRequests())
                .containsExactly(new FakePaymentClient.PayRequest(member.getCardNo(), 52_000));
    }

    @Test
    void 주문하면_상품_재고가_수량만큼_차감된다() {
        // given
        Member member = memberRepository.save(aMember().build());
        Product product = productRepository.save(aProduct().name("코트").price(60_000).stock(5).build());

        // when
        orderService.order(command(member.getId(), List.of(product.getId()), List.of(2), null));

        // then
        assertThat(product.getStock()).isEqualTo(3);
    }

    @Test
    void 주문한_날짜가_금액_계산에_반영된다() {
        // given
        OrderService sundayOrderService = orderServiceOn(DayOfWeek.SUNDAY);
        Member member = memberRepository.save(aMember().grade(Grade.GOLD).build());
        Product product = productRepository.save(aProduct().name("코트").price(60_000).build());

        // when
        OrderResult result = sundayOrderService.order(command(member.getId(), List.of(product.getId()), List.of(1), null));

        // then
        // 60,000 × 0.95 = 57,000. 일요일이라 1,000원 추가 할인
        assertThat(result.total()).isEqualTo(56_000);
    }

    @Test
    void 존재하지_않는_회원은_주문할_수_없다() {
        Product product = productRepository.save(aProduct().build());

        assertThatThrownBy(() -> orderService.order(command(999L, List.of(product.getId()), List.of(1), null)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("존재하지 않는 회원입니다: 999");
    }

    @Test
    void 존재하지_않는_상품은_주문할_수_없다() {
        Member member = memberRepository.save(aMember().build());

        assertThatThrownBy(() -> orderService.order(command(member.getId(), List.of(999L), List.of(1), null)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("존재하지 않는 상품입니다: 999");
    }

    @Test
    void 존재하지_않는_상품이_여러_개면_전부_알려준다() {
        Member member = memberRepository.save(aMember().build());
        Product product = productRepository.save(aProduct().build());

        assertThatThrownBy(() -> orderService.order(command(member.getId(), List.of(product.getId(), 998L, 999L), List.of(1, 1, 1), null)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("존재하지 않는 상품입니다: 998, 999");
    }

    @Test
    void 존재하지_않는_쿠폰으로는_주문할_수_없다() {
        Member member = memberRepository.save(aMember().build());
        Product product = productRepository.save(aProduct().build());

        assertThatThrownBy(() -> orderService.order(command(member.getId(), List.of(product.getId()), List.of(1), "NO-SUCH")))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("존재하지 않는 쿠폰입니다: NO-SUCH");
    }

    @Test
    void 사용_자격이_없는_쿠폰이면_결제_전에_주문이_거부된다() {
        Member member = memberRepository.save(aMember().grade(Grade.VIP).build());
        Product product = productRepository.save(aProduct().build());
        couponRepository.save(aCoupon().code("FREE").freeShipping().build());

        assertThatThrownBy(() -> orderService.order(command(member.getId(), List.of(product.getId()), List.of(1), "FREE")))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("VIP 회원은 무료 배송 쿠폰을 사용할 수 없습니다.");
        assertThat(paymentClient.payRequests()).isEmpty();
    }

    /** 평행 리스트를 상품·수량 쌍으로 묶은 주문 커맨드를 만든다. */
    private static OrderCommand command(Long memberId, List<Long> productIds, List<Integer> quantities, String couponCode) {
        return command(memberId, productIds, quantities, couponCode, 0);
    }

    private static OrderCommand command(Long memberId, List<Long> productIds, List<Integer> quantities, String couponCode, int usePoints) {
        List<OrderCommand.OrderItem> items = new java.util.ArrayList<>();
        for (int i = 0; i < productIds.size(); i++) {
            items.add(new OrderCommand.OrderItem(productIds.get(i), quantities.get(i)));
        }
        return new OrderCommand(memberId, items, couponCode, usePoints);
    }

    /** 원하는 요일로 고정한 주문 서비스를 조립한다. */
    private OrderService orderServiceOn(DayOfWeek dayOfWeek) {
        CouponService couponService = new CouponService(couponRepository, new CouponUsagePolicy());
        return new OrderService(new MemberService(memberRepository), new ProductService(productRepository),
                couponService, orderPricingPolicy, new PointEarningPolicy(), new PointUsagePolicy(), paymentClient, emailSender, clockOn(dayOfWeek));
    }

    /** 원하는 요일의 정오로 고정한 시계를 만든다. 날짜 자체는 의미 없다. */
    private static Clock clockOn(DayOfWeek dayOfWeek) {
        ZoneId zone = ZoneId.of("Asia/Seoul");
        LocalDate date = LocalDate.of(2026, 1, 1).with(TemporalAdjusters.nextOrSame(dayOfWeek));
        return Clock.fixed(date.atTime(12, 0).atZone(zone).toInstant(), zone);
    }
}