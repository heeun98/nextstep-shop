package nextstep.domain.order;

import lombok.RequiredArgsConstructor;
import nextstep.domain.coupon.CouponReader;
import nextstep.domain.member.Member;
import nextstep.domain.member.MemberReader;
import nextstep.domain.product.Product;
import nextstep.domain.product.ProductReader;
import nextstep.domain.product.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class OrderService {

    private final MemberReader memberReader;
    private final ProductReader productReader;
    private final ProductRepository productRepository;
    private final CouponReader couponReader;
    private final OrderPricingPolicy orderPricingPolicy;
    private final PaymentClient paymentClient;
    private final EmailSender emailSender;
    private final Clock clock;

    public int order(Long memberId, List<Long> productIds, List<Integer> quantities, String couponCode) {
        Member member = memberReader.read(memberId);

        Order order = new Order(member.getGrade(), createOrderLines(productIds, quantities), findCoupon(couponCode), LocalDate.now(clock));

        int total = orderPricingPolicy.paymentTotalOf(order);

        paymentClient.pay(member.getCardNo(), total);
        emailSender.send(member.getEmail(), "주문 완료: " + total);
        return total;
    }

    private OrderLines createOrderLines(List<Long> productIds, List<Integer> quantities) {
        Map<Long, Product> products = productReader.readAllByIds(productIds);
        List<OrderLine> lines = new ArrayList<>();
        for (int i = 0; i < productIds.size(); i++) {
            lines.add(purchase(products.get(productIds.get(i)), quantities.get(i)));
        }
        return new OrderLines(lines);
    }

    /** 재고를 차감하고, 주문 시점의 상품 정보를 스냅샷으로 담은 주문 항목을 만든다. */
    private OrderLine purchase(Product product, int quantity) {
        product.decreaseStock(quantity);
        productRepository.save(product);    // 순수 도메인 모델이라 변경감지가 없다. 명시적으로 저장한다.
        return new OrderLine(product.getName(), product.getPrice(), quantity);
    }

    private Optional<OrderCoupon> findCoupon(String couponCode) {
        if (couponCode == null) {
            return Optional.empty();
        }
        return Optional.of(OrderCoupon.from(couponReader.read(couponCode)));
    }
}
