package nextstep.domain.order;

import lombok.RequiredArgsConstructor;
import nextstep.domain.coupon.Coupon;
import nextstep.domain.member.Member;
import nextstep.domain.product.Product;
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
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class OrderService {

    private final MemberRepository memberRepository;
    private final ProductRepository productRepository;
    private final CouponRepository couponRepository;
    private final OrderPricingPolicy orderPricingPolicy;
    private final PaymentClient paymentClient;
    private final EmailSender emailSender;
    private final Clock clock;

    public int order(Long memberId, List<Long> productIds, List<Integer> quantities, String couponCode) {
        Member member = memberRepository.findById(memberId).orElseThrow();
        Order order = new Order(member, createOrderLines(productIds, quantities), findCoupon(couponCode), LocalDate.now(clock));
        int total = orderPricingPolicy.apply(order);

        paymentClient.pay(member.getCardNo(), total);
        emailSender.send(member.getEmail(), "주문 완료: " + total);
        return total;
    }

    /** 재고를 차감하고, 주문 시점의 상품 정보를 스냅샷으로 담은 주문 항목을 만든다. */
    private OrderLines createOrderLines(List<Long> productIds, List<Integer> quantities) {
        Map<Long, Product> products = productRepository.findAllByIdIn(productIds).stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));
        List<OrderLine> lines = new ArrayList<>();
        for (int i = 0; i < productIds.size(); i++) {
            Product product = products.get(productIds.get(i));
            int quantity = quantities.get(i);
            product.decreaseStock(quantity);
            lines.add(new OrderLine(product.getName(), product.getPrice(), quantity));
        }
        return new OrderLines(lines);
    }

    private Optional<Coupon> findCoupon(String couponCode) {
        if (couponCode == null) {
            return Optional.empty();
        }
        return Optional.of(couponRepository.findByCode(couponCode));
    }
}
