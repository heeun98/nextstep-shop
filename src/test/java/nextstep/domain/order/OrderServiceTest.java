package nextstep.domain.order;

import nextstep.domain.common.BusinessRuleException;
import nextstep.domain.coupon.Coupon;
import nextstep.fake.FakeCouponRepository;
import nextstep.fake.FakeEmailSender;
import nextstep.fake.FakeMemberRepository;
import nextstep.fake.FakePaymentClient;
import nextstep.fake.FakeProductRepository;
import nextstep.domain.member.Grade;
import nextstep.domain.member.Member;
import nextstep.domain.order.GradeDiscountPolicy;
import nextstep.domain.product.Product;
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
 * 레거시 OrderService의 현재 동작을 고정하는 테스트(특성 테스트).
 * 아래 예제를 복사해 Given의 값만 바꿔 가며 케이스를 추가한다.
 */
class OrderServiceTest {

    private final FakeMemberRepository memberRepository = new FakeMemberRepository();
    private final FakeProductRepository productRepository = new FakeProductRepository();
    private final FakeCouponRepository couponRepository = new FakeCouponRepository();
    private final FakePaymentClient paymentClient = new FakePaymentClient();
    private final FakeEmailSender emailSender = new FakeEmailSender();
    // 평일로 고정한 시계. 일요일 할인 분기를 타지 않는다.
    private final GradeDiscountPolicy gradeDiscountPolicy = new GradeDiscountPolicy();
    private final OrderService orderService = new OrderService(memberRepository, productRepository, couponRepository, gradeDiscountPolicy, paymentClient, emailSender, clockOn(DayOfWeek.MONDAY));

    @Test
    void 골드_회원은_상품_금액에서_5퍼센트_할인된_금액을_결제한다() {
        // given
        Member member = memberRepository.save(aMember().grade(Grade.GOLD).build());
        Product product = productRepository.save(aProduct().name("코트").price(60_000).build());

        // when
        int orderMoney = orderService.order(member.getId(), List.of(product.getId()), List.of(1), null);

        // then
        // 60,000 × 0.95 = 57,000. 50,000원 이상이라 배송비 없음
        assertThat(orderMoney).isEqualTo(57_000);
        assertThat(paymentClient.payRequests())
                .containsExactly(new FakePaymentClient.PayRequest(member.getCardNo(), 57_000));
        assertThat(emailSender.sendRequests())
                .containsExactly(new FakeEmailSender.SendRequest(member.getEmail(), "주문 완료: 57000"));
    }

    @Test
    void 일요일에는_결제_금액에서_1000원이_추가로_할인된다() {
        // given
        OrderService sundayOrderService = new OrderService(memberRepository, productRepository, couponRepository, gradeDiscountPolicy, paymentClient, emailSender, clockOn(DayOfWeek.SUNDAY));
        Member member = memberRepository.save(aMember().grade(Grade.GOLD).build());
        Product product = productRepository.save(aProduct().name("코트").price(60_000).build());

        // when
        int orderMoney = sundayOrderService.order(member.getId(), List.of(product.getId()), List.of(1), null);

        // then
        // 60,000 × 0.95 = 57,000. 일요일이라 1,000원 추가 할인
        assertThat(orderMoney).isEqualTo(56_000);
    }

    @Test
    void 할인_후_금액이_5만원_미만이면_배송비_3000원이_붙는다() {
        // given
        Member member = memberRepository.save(aMember().grade(Grade.NORMAL).build());
        Product product = productRepository.save(aProduct().name("티셔츠").price(30_000).build());

        // when
        int orderMoney = orderService.order(member.getId(), List.of(product.getId()), List.of(1), null);

        // then
        // 30,000 + 배송비 3,000
        assertThat(orderMoney).isEqualTo(33_000);
    }

    @Test
    void 할인_후_금액이_정확히_5만원이면_배송비가_없다() {
        // given
        Member member = memberRepository.save(aMember().grade(Grade.NORMAL).build());
        Product product = productRepository.save(aProduct().name("셔츠").price(50_000).build());

        // when
        int orderMoney = orderService.order(member.getId(), List.of(product.getId()), List.of(1), null);

        // then
        assertThat(orderMoney).isEqualTo(50_000);
    }

    @Test
    void VIP는_5만원_미만이어도_배송비가_없다() {
        // given
        Member member = memberRepository.save(aMember().grade(Grade.VIP).build());
        Product product = productRepository.save(aProduct().name("티셔츠").price(30_000).build());

        // when
        int orderMoney = orderService.order(member.getId(), List.of(product.getId()), List.of(1), null);

        // then
        // 30,000 × 0.9 = 27,000. VIP라 배송비 면제
        assertThat(orderMoney).isEqualTo(27_000);
    }

    @Test
    void 무료_배송_쿠폰을_쓰면_5만원_미만이어도_배송비가_없다() {
        // given
        Member member = memberRepository.save(aMember().grade(Grade.NORMAL).build());
        Product product = productRepository.save(aProduct().name("티셔츠").price(30_000).build());
        Coupon coupon = couponRepository.save(aCoupon().code("FREE-SHIP").freeShipping().build());

        // when
        int orderMoney = orderService.order(member.getId(), List.of(product.getId()), List.of(1), coupon.getCode());

        // then
        // 배송비 면제, 상품 금액은 그대로
        assertThat(orderMoney).isEqualTo(30_000);
    }

    @Test
    void 상품_합계가_1만원_미만이면_무료_배송_쿠폰이_적용되지_않는다() {
        // given
        Member member = memberRepository.save(aMember().grade(Grade.NORMAL).build());
        Product product = productRepository.save(aProduct().name("양말").price(9_000).build());
        Coupon coupon = couponRepository.save(aCoupon().code("FREE-SHIP").freeShipping().build());

        // when
        int orderMoney = orderService.order(member.getId(), List.of(product.getId()), List.of(1), coupon.getCode());

        // then
        // 쿠폰 미적용이라 배송비 3,000원 부과
        assertThat(orderMoney).isEqualTo(12_000);
    }

    @Test
    void VIP는_무료_배송_쿠폰을_사용할_수_없다() {
        // given
        Member member = memberRepository.save(aMember().grade(Grade.VIP).build());
        Product product = productRepository.save(aProduct().name("티셔츠").price(30_000).build());
        Coupon coupon = couponRepository.save(aCoupon().code("FREE-SHIP").freeShipping().build());

        // when & then
        assertThatThrownBy(() -> orderService.order(member.getId(), List.of(product.getId()), List.of(1), coupon.getCode()))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("VIP 회원은 무료 배송 쿠폰을 사용할 수 없습니다.");
    }

    /** 원하는 요일의 정오로 고정한 시계를 만든다. 날짜 자체는 의미 없다. */
    private static Clock clockOn(DayOfWeek dayOfWeek) {
        ZoneId zone = ZoneId.of("Asia/Seoul");
        LocalDate date = LocalDate.of(2026, 1, 1).with(TemporalAdjusters.nextOrSame(dayOfWeek));
        return Clock.fixed(date.atTime(12, 0).atZone(zone).toInstant(), zone);
    }
}
