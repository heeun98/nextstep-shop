package nextstep.domain.product;

import lombok.Getter;
import nextstep.domain.common.BusinessRuleException;

/** 상품. JPA에 의존하지 않는 순수 도메인 모델이다. */
@Getter
public class Product {

    private Long id;
    private final String name;
    private final int price;
    private int stock;

    public Product(Long id, String name, int price, int stock) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    public Product(String name, int price, int stock) {
        this(null, name, price, stock);
    }

    /** 재고를 수량만큼 차감한다. 재고가 모자라면 주문할 수 없다. */
    public void decreaseStock(int quantity) {
        if (stock < quantity) {
            throw new BusinessRuleException("재고가 부족합니다: " + name);
        }
        this.stock -= quantity;
    }
}
