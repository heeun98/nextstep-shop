package nextstep.order.application;

import lombok.RequiredArgsConstructor;
import nextstep.coupon.application.CouponService;
import nextstep.coupon.domain.Coupon;
import nextstep.member.application.MemberService;
import nextstep.member.domain.Member;
import nextstep.member.domain.Point;
import nextstep.order.application.OrderCommand.OrderItem;
import nextstep.order.domain.AppliedCoupon;
import nextstep.order.domain.Money;
import nextstep.order.domain.Order;
import nextstep.order.domain.OrderLine;
import nextstep.order.domain.OrderLines;
import nextstep.order.domain.notification.EmailSender;
import nextstep.order.domain.payment.PaymentClient;
import nextstep.order.domain.pricing.OrderPricingPolicy;
import nextstep.order.domain.pricing.PointEarningPolicy;
import nextstep.order.domain.pricing.PointUsagePolicy;
import nextstep.product.application.ProductService;
import nextstep.product.application.PurchaseItem;
import nextstep.product.domain.Product;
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

    private final MemberService memberService;
    private final ProductService productService;
    private final CouponService couponService;
    private final OrderPricingPolicy orderPricingPolicy;
    private final PointEarningPolicy pointEarningPolicy;
    private final PointUsagePolicy pointUsagePolicy;
    private final PaymentClient paymentClient;
    private final EmailSender emailSender;
    private final Clock clock;

    public OrderResult order(OrderCommand command) {
        Member member = memberService.find(command.memberId());
        OrderLines orderLines = purchaseAll(command.items());
        AppliedCoupon coupon = applyCoupon(member, command.couponCode());
        Order order = new Order(member.getGrade(), orderLines, coupon, LocalDate.now(clock));


        Money totalBeforePoints = orderPricingPolicy.paymentTotalOf(order);
        Point usedPoints = pointUsagePolicy.usedPoints(command.usePoints(), totalBeforePoints);



        member.use(usedPoints);  // 영속 상태라 변경감지로 저장된다
        Money total = totalBeforePoints.minusToZero(Money.of(usedPoints.value()));
        Point earned = earnPoints(member, order, total);
        paymentClient.pay(member.getCardNo(), total.value());
        emailSender.send(member.getEmail(), "주문 완료: " + total.value());
        return new OrderResult(total.value(), usedPoints.value(), earned.value());
    }

    /** 적립 대상(결제 금액 − 배송비)의 등급 적립률만큼 회원에게 포인트를 적립한다. */
    private Point earnPoints(Member member, Order order, Money total) {
        Money earnTarget = total.minusToZero(orderPricingPolicy.shippingFeeOf(order));
        Point earned = pointEarningPolicy.earned(order.getMemberGrade(), earnTarget);
        member.earn(earned);  // 영속 상태라 변경감지로 저장된다
        return earned;
    }

    /** 상품들을 구매(재고 차감)하고, 구매 시점의 상품 정보를 주문 항목 스냅샷으로 담는다. */
    private OrderLines purchaseAll(List<OrderItem> items) {
        List<PurchaseItem> purchaseItems = items.stream()
                .map(item -> new PurchaseItem(item.productId(), item.quantity()))
                .toList();
        List<Product> products = productService.purchaseAll(purchaseItems);
        return createOrderLines(items, products);
    }

    /** 구매한 상품들을 주문 시점의 스냅샷인 주문 항목으로 번역한다. 두 목록은 요청 순서로 정렬되어 있다. */
    private OrderLines createOrderLines(List<OrderItem> items, List<Product> products) {
        List<OrderLine> lines = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            Product product = products.get(i);
            lines.add(new OrderLine(product.getName(), product.getPrice(), items.get(i).quantity()));
        }
        return new OrderLines(lines);
    }

    /** 사용 가능한 쿠폰을 받아 주문 시점의 적용쿠폰 기록으로 담는다. 쿠폰이 없는 주문이면 null. */
    private AppliedCoupon applyCoupon(Member member, String couponCode) {
        if (couponCode == null) {
            return null;
        }
        Coupon coupon = couponService.findUsable(member.getGrade(), couponCode);
        return new AppliedCoupon(coupon.getCode(), coupon.benefit());
    }
}
