package nextstep.order.application;

import nextstep.order.domain.pricing.UsePoints;

import java.util.List;

/** 주문 유스케이스의 입력. 식별자는 id로, 의미 있는 값은 값 객체로 담는다. 상품과 수량은 쌍으로 묶어 길이 불일치가 표현될 수 없게 한다. */
public record OrderCommand(Long memberId, List<OrderItem> items, String couponCode, UsePoints usePoints) {

    public record OrderItem(Long productId, int quantity) {
    }

    public List<Long> productIds() {
        return items.stream().map(OrderItem::productId).toList();
    }
}
