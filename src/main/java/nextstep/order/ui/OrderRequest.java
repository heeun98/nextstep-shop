package nextstep.order.ui;

import lombok.Getter;
import lombok.NoArgsConstructor;
import nextstep.common.BusinessRuleException;
import nextstep.order.application.OrderCommand;
import nextstep.order.application.OrderCommand.OrderItem;
import nextstep.order.domain.pricing.UsePoints;

import java.util.ArrayList;
import java.util.List;

@Getter
@NoArgsConstructor
public class OrderRequest {

    private Long memberId;
    private List<Long> productIds;
    private List<Integer> quantities;
    private String couponCode;
    private Integer usePoints;  // 선택 — 생략(null)하면 포인트를 쓰지 않는 주문이다

    /** 평행 리스트(productIds·quantities)를 상품·수량 쌍으로 묶어 커맨드로 변환한다. */
    public OrderCommand toCommand() {
        if (productIds.size() != quantities.size()) {
            throw new BusinessRuleException("상품 목록과 수량 목록의 개수가 일치하지 않습니다.");
        }
        List<OrderItem> items = new ArrayList<>();
        for (int i = 0; i < productIds.size(); i++) {
            items.add(new OrderItem(productIds.get(i), quantities.get(i)));
        }
        return new OrderCommand(memberId, items, couponCode, usePoints == null ? UsePoints.none() : new UsePoints(usePoints));
    }
}
