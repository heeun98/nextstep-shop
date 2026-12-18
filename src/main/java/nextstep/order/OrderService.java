package nextstep.order;

import lombok.RequiredArgsConstructor;
import nextstep.member.Member;
import nextstep.member.MemberReader;
import nextstep.order.OrderCommand.OrderItem;
import nextstep.product.Product;
import nextstep.product.ProductService;
import nextstep.product.PurchaseItem;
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

    private final MemberReader memberReader;
    private final ProductService productService;
    private final CouponApplier couponApplier;
    private final OrderPricingPolicy orderPricingPolicy;
    private final PaymentClient paymentClient;
    private final EmailSender emailSender;
    private final Clock clock;

    public int order(OrderCommand command) {
        Member member = memberReader.read(command.memberId());
        OrderLines orderLines = purchaseAll(command.items());
        AppliedCoupon coupon = couponApplier.apply(member.getGrade(), command.couponCode()).orElse(null);
        Order order = new Order(member.getGrade(), orderLines, coupon, LocalDate.now(clock));
        int total = orderPricingPolicy.paymentTotalOf(order);
        paymentClient.pay(member.getCardNo(), total);
        emailSender.send(member.getEmail(), "주문 완료: " + total);
        return total;
    }

    /** 상품들을 구매(재고 차감)하고, 구매 시점의 상품 정보를 주문 항목 스냅샷으로 담는다. */
    private OrderLines purchaseAll(List<OrderItem> items) {
        List<PurchaseItem> purchaseItems = items.stream()
                .map(item -> new PurchaseItem(item.productId(), item.quantity()))
                .toList();
        List<Product> products = productService.purchaseAll(purchaseItems);
        List<OrderLine> lines = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            Product product = products.get(i);
            lines.add(new OrderLine(product.getName(), product.getPrice(), items.get(i).quantity()));
        }
        return new OrderLines(lines);
    }
}
