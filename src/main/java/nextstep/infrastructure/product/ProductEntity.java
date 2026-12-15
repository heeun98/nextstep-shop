package nextstep.infrastructure.product;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import nextstep.domain.product.Product;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

/** 상품 영속성 모델. product 테이블과의 매핑만 담당한다. */
@Entity
@Table(name = "product")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProductEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private int price;

    private int stock;

    private ProductEntity(Long id, String name, int price, int stock) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    static ProductEntity from(Product product) {
        return new ProductEntity(product.getId(), product.getName(), product.getPrice(), product.getStock());
    }

    Product toDomain() {
        return new Product(id, name, price, stock);
    }
}
