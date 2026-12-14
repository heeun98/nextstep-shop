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
        int itemTotal = sumItemTotal(productIds, quantities);
        int total = orderPriceCalculator.calculate(member, itemTotal, findCoupon(couponCode), LocalDate.now(clock));
        decreaseStocks(productIds, quantities);
        paymentClient.pay(member.getCardNo(), total);
        emailSender.send(member.getEmail(), "주문 완료: " + total);
        return total;
    }

    /** 상품 금액 합계 (할인 전) */
    private int sumItemTotal(List<Long> productIds, List<Integer> quantities) {
        int itemTotal = 0;
        for (int i = 0; i < productIds.size(); i++) {
            Product product = productRepository.findById(productIds.get(i));
            itemTotal += product.orderAmount(quantities.get(i));
        }
        return itemTotal;
    }

    private void decreaseStocks(List<Long> productIds, List<Integer> quantities) {
        for (int i = 0; i < productIds.size(); i++) {
            Product product = productRepository.findById(productIds.get(i));
            product.decreaseStock(quantities.get(i));
        }
    }

    private Coupon findCoupon(String couponCode) {
        if (couponCode == null) {
            return null;
        }
        return couponRepository.findByCode(couponCode);
    }
}