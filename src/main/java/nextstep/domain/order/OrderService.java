package nextstep.domain.order;

import lombok.RequiredArgsConstructor;
import nextstep.domain.common.BusinessRuleException;
import nextstep.domain.coupon.Coupon;
import nextstep.infrastructure.coupon.CouponRepository;
import nextstep.domain.member.Member;
import nextstep.infrastructure.member.MemberRepository;
import nextstep.domain.order.GradeDiscountPolicy;
import nextstep.infrastructure.order.EmailSender;
import nextstep.infrastructure.order.PaymentClient;
import nextstep.domain.product.Product;
import nextstep.infrastructure.product.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class OrderService {

    private final MemberRepository memberRepository;
    private final ProductRepository productRepository;
    private final CouponRepository couponRepository;
    private final GradeDiscountPolicy gradeDiscountPolicy;
    private final PaymentClient paymentClient;
    private final EmailSender emailSender;
    private final Clock clock;

    public int order(Long memberId, List<Long> productIds, List<Integer> quantities, String couponCode) {
        Member member = memberRepository.findById(memberId).orElseThrow();

        int itemTotal = 0;  // 상품 금액 합계 (할인 전)
        for (int i = 0; i < productIds.size(); i++) {
            Product p = productRepository.findById(productIds.get(i));
            itemTotal += p.orderAmount(quantities.get(i));
        }

        int total = calculateDiscountedTotal(member, itemTotal, couponCode);

        for (int i = 0; i < productIds.size(); i++) {   // 재고 차감
            Product p = productRepository.findById(productIds.get(i));
            p.decreaseStock(quantities.get(i));
        }

        paymentClient.pay(member.getCardNo(), total);
        emailSender.send(member.getEmail(), "주문 완료: " + total);

        return total;
    }

    /** 등급·쿠폰 할인과 배송비, 일요일 할인을 적용한 최종 결제 금액을 계산한다. */
    private int calculateDiscountedTotal(Member member, int itemTotal, String couponCode) {
        int total = gradeDiscountPolicy.apply(member.getGrade(), itemTotal);

        boolean freeShipping = false;
        if (couponCode != null) {
            Coupon coupon = couponRepository.findByCode(couponCode);
            if (coupon.isFreeShipping()) {
                if (member.isVip())
                    throw new BusinessRuleException("VIP 회원은 무료 배송 쿠폰을 사용할 수 없습니다.");
                freeShipping = coupon.qualifiesFreeShipping(itemTotal);
            } else {
                total = coupon.applyDiscount(total);
            }
        }

        if (total < 50000 && !member.isVip() && !freeShipping) total += 3000;
        if (LocalDate.now(clock).getDayOfWeek() == DayOfWeek.SUNDAY) total -= 1000;

        return total;
    }
}
