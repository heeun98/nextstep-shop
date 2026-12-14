package nextstep.product.domain;

import org.junit.jupiter.api.Test;

import static nextstep.fixture.ProductBuilder.aProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProductTest {

    @Test
    void 주문_금액은_가격과_수량의_곱이다() {
        Product product = aProduct().price(10_000).stock(5).build();

        assertThat(product.orderAmount(3)).isEqualTo(30_000);
    }

    @Test
    void 재고보다_많은_수량은_주문할_수_없다() {
        Product product = aProduct().stock(2).build();

        assertThatThrownBy(() -> product.orderAmount(3))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("재고 부족");
    }

    @Test
    void 재고를_수량만큼_차감한다() {
        Product product = aProduct().stock(5).build();

        product.decreaseStock(3);

        assertThat(product.getStock()).isEqualTo(2);
    }
}