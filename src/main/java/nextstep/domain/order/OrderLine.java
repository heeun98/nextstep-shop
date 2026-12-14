package nextstep.domain.order;

import nextstep.domain.product.Product;

/** 주문 항목. 상품과 주문 수량을 묶는다. */
public class OrderLine {

    private final Product product;
    private final int quantity;

    public OrderLine(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    /** 이 항목의 주문 금액. 재고가 모자라면 주문할 수 없다. */
    public int amount() {
        return product.orderAmount(quantity);
    }

    public void decreaseStock() {
        product.decreaseStock(quantity);
    }
}
