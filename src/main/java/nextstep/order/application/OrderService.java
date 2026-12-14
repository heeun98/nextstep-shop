package nextstep.order.application;

import lombok.RequiredArgsConstructor;
import nextstep.common.domain.BusinessRuleException;
import nextstep.coupon.domain.Coupon;
import nextstep.coupon.domain.CouponType;
import nextstep.coupon.infra.CouponRepository;
import nextstep.member.domain.Grade;
import nextstep.member.domain.Member;
import nextstep.member.infra.MemberRepository;
import nextstep.order.domain.GradeDiscountPolicy;
import nextstep.order.infra.EmailSender;
import nextstep.order.infra.PaymentClient;
import nextstep.product.domain.Product;
import nextstep.product.infra.ProductRepository;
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
            if (p.getStock() < quantities.get(i)) throw new RuntimeException("재고 부족");
            itemTotal += p.getPrice() * quantities.get(i);
        }

        int total = calculateDiscountedTotal(member, itemTotal, couponCode);

        for (int i = 0; i < productIds.size(); i++) {   // 재고 차감
            Product p = productRepository.findById(productIds.get(i));
            p.setStock(p.getStock() - quantities.get(i));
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
            Coupon c = couponRepository.findByCode(couponCode);
            if (c.getType() == CouponType.FIXED_AMOUNT) total -= c.getAmount();
            else if (c.getType() == CouponType.FIXED_RATE) total = total - total * c.getRate() / 100;
            else if (c.getType() == CouponType.FREE_SHIPPING) {
                if (member.getGrade() == Grade.VIP)
                    throw new BusinessRuleException("VIP 회원은 무료 배송 쿠폰을 사용할 수 없습니다.");
                if (itemTotal >= 10000) freeShipping = true;    // 10,000원 미만이면 쿠폰 미적용
            }
        }

        if (total < 50000 && member.getGrade() != Grade.VIP && !freeShipping) total += 3000;
        if (LocalDate.now(clock).getDayOfWeek() == DayOfWeek.SUNDAY) total -= 1000;

        return total;
    }
}
