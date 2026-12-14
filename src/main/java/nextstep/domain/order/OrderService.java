package nextstep.domain.order;

import lombok.RequiredArgsConstructor;
import nextstep.domain.coupon.Coupon;
import nextstep.domain.member.Member;
import nextstep.infrastructure.coupon.CouponRepository;
import nextstep.infrastructure.member.MemberRepository;
import nextstep.infrastructure.order.EmailSender;
import nextstep.infrastructure.order.PaymentClient;
import nextstep.infrastructure.product.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class OrderService {

    private final MemberRepository memberRepository;
    private final ProductRepository productRepository;
    private final CouponRepository couponRepository;
    private final OrderPriceCalculator orderPriceCalculator;
    private final PaymentClient paymentClient;
    private final EmailSender emailSender;
    private final Clock clock;

    public int order(Long memberId, List<Long> productIds, List<Integer> quantities, String couponCode) {
        Member member = memberRepository.findById(memberId).orElseThrow();
        OrderLines orderLines = loadOrderLines(productIds, quantities);
        int itemTotal = orderLines.totalAmount();
        int total = orderPriceCalculator.calculate(member, itemTotal, findCoupon(couponCode), LocalDate.now(clock));
        orderLines.decreaseStocks();
        paymentClient.pay(member.getCardNo(), total);
        emailSender.send(member.getEmail(), "주문 완료: " + total);
        return total;
    }

    private OrderLines loadOrderLines(List<Long> productIds, List<Integer> quantities) {
        List<OrderLine> lines = new ArrayList<>();
        for (int i = 0; i < productIds.size(); i++) {
            lines.add(new OrderLine(productRepository.findById(productIds.get(i)), quantities.get(i)));
        }
        return new OrderLines(lines);
    }

    private Coupon findCoupon(String couponCode) {
        if (couponCode == null) {
            return null;
        }
        return couponRepository.findByCode(couponCode);
    }
}