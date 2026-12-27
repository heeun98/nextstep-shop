package nextstep.order.application;

import java.util.List;

/** 주문 유스케이스의 입력. 상품과 수량을 쌍으로 묶어 길이 불일치가 표현될 수 없게 한다. */
public record OrderCommand(Long memberId, List<OrderItem> items, String couponCode, int usePoints) {

    public record OrderItem(Long productId, int quantity) {
    }

    public List<Long> productIds() {
        return items.stream().map(OrderItem::productId).toList();
    }
}
