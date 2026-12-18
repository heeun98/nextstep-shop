package nextstep.product.domain;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import nextstep.common.BusinessRuleException;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

/** 상품. 도메인 모델이 영속성 모델을 겸한다 — 두 요구가 갈라지면 그때 분리한다. */
@Entity
@Table(name = "product")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private int price;

    private int stock;

    public Product(String name, int price, int stock) {
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    /** 재고를 수량만큼 차감한다. 재고가 모자라면 주문할 수 없다. */
    public void decreaseStock(int quantity) {
        if (stock < quantity) {
            throw new BusinessRuleException("재고가 부족합니다: " + name);
        }
        this.stock -= quantity;
    }
}
