package nextstep.domain.order;

import java.util.List;

/** 주문 항목 일급 컬렉션. */
public class OrderLines {

    private final List<OrderLine> lines;

    public OrderLines(List<OrderLine> lines) {
        this.lines = List.copyOf(lines);
    }

    /** 상품 금액 합계 (할인 전) */
    public int totalAmount() {
        int total = 0;
        for (OrderLine line : lines) {
            total += line.amount();
        }
        return total;
    }

    public void decreaseStocks() {
        for (OrderLine line : lines) {
            line.decreaseStock();
        }
    }
}