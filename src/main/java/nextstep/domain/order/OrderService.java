package nextstep.domain.order;

import lombok.RequiredArgsConstructor;
import nextstep.domain.common.BusinessRuleException;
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
        int itemTotal = sumItemTotal(productIds, quantities);
        int total = calculateDiscountedTotal(member, itemTotal, couponCode);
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

    /** 등급·쿠폰 할인과 배송비, 일요일 할인을 적용한 최종 결제 금액을 계산한다. */
    private int calculateDiscountedTotal(Member member, int itemTotal, String couponCode) {
        int total = gradeDiscountPolicy.apply(member.getGrade(), itemTotal);
        boolean freeShipping = false;
        if (couponCode != null) {
            Coupon coupon = couponRepository.findByCode(couponCode);
            validateCouponUsable(member, coupon);
            total = coupon.applyDiscount(total);
            freeShipping = coupon.qualifiesFreeShipping(itemTotal);
        }
        total += shippingFee(member, total, freeShipping);
        total -= sundayDiscount();
        return total;
    }

    private void validateCouponUsable(Member member, Coupon coupon) {
        if (coupon.isFreeShipping() && member.isVip()) {
            throw new BusinessRuleException("VIP 회원은 무료 배송 쿠폰을 사용할 수 없습니다.");
        }
    }

    /** 할인 후 금액이 50,000원 미만이면 배송비 3,000원. VIP와 무료 배송 쿠폰은 면제. */
    private int shippingFee(Member member, int total, boolean freeShipping) {
        if (total < 50000 && !member.isVip() && !freeShipping) {
            return 3000;
        }
        return 0;
    }

    private int sundayDiscount() {
        if (LocalDate.now(clock).getDayOfWeek() == DayOfWeek.SUNDAY) {
            return 1000;
        }
        return 0;
    }
}