package nextstep.order.domain;

/** 주문 항목. 주문 시점의 상품 정보를 값으로 보존하는 불변 값 객체. */
public class OrderLine {

    private final String productName;   // 주문 당시 상품명
    private final int price;            // 주문 당시 가격
    private final int quantity;

    public OrderLine(String productName, int price, int quantity) {
        this.productName = productName;
        this.price = price;
        this.quantity = quantity;
    }

    /** 이 항목의 주문 금액 */
    public int amount() {
        return price * quantity;
    }
}