package nextstep.order.application;

import nextstep.fake.FakeCouponRepository;
import nextstep.fake.FakeEmailSender;
import nextstep.fake.FakeMemberRepository;
import nextstep.fake.FakePaymentClient;
import nextstep.fake.FakeProductRepository;
import nextstep.member.domain.Grade;
import nextstep.member.domain.Member;
import nextstep.order.domain.GradeDiscountPolicy;
import nextstep.product.domain.Product;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

import static nextstep.fixture.MemberBuilder.aMember;
import static nextstep.fixture.ProductBuilder.aProduct;
import static org.assertj.core.api.Assertions.assertThat;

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

    /** 원하는 요일의 정오로 고정한 시계를 만든다. 날짜 자체는 의미 없다. */
    private static Clock clockOn(DayOfWeek dayOfWeek) {
        ZoneId zone = ZoneId.of("Asia/Seoul");
        LocalDate date = LocalDate.of(2026, 1, 1).with(TemporalAdjusters.nextOrSame(dayOfWeek));
        return Clock.fixed(date.atTime(12, 0).atZone(zone).toInstant(), zone);
    }
}
