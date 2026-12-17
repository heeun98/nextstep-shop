package nextstep.presentation.order;

import lombok.Getter;
import lombok.NoArgsConstructor;
import nextstep.domain.common.BusinessRuleException;
import nextstep.domain.order.OrderCommand;
import nextstep.domain.order.OrderCommand.OrderItem;

import java.util.ArrayList;
import java.util.List;

@Getter
@NoArgsConstructor
public class OrderRequest {

    private Long memberId;
    private List<Long> productIds;
    private List<Integer> quantities;
    private String couponCode;

    /** 평행 리스트(productIds·quantities)를 상품·수량 쌍으로 묶어 커맨드로 변환한다. */
    public OrderCommand toCommand() {
        if (productIds.size() != quantities.size()) {
            throw new BusinessRuleException("상품 목록과 수량 목록의 개수가 일치하지 않습니다.");
        }
        List<OrderItem> items = new ArrayList<>();
        for (int i = 0; i < productIds.size(); i++) {
            items.add(new OrderItem(productIds.get(i), quantities.get(i)));
        }
        return new OrderCommand(memberId, items, couponCode);
    }
}
