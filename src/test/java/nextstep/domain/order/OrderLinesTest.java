package nextstep.domain.order;

import nextstep.domain.product.Product;
import org.junit.jupiter.api.Test;

import java.util.List;

import static nextstep.fixture.ProductBuilder.aProduct;
import static org.assertj.core.api.Assertions.assertThat;

class OrderLinesTest {

    @Test
    void 주문_금액_합계는_항목별_금액의_합이다() {
        Product coat = aProduct().name("코트").price(60_000).build();
        Product shirt = aProduct().name("셔츠").price(20_000).build();
        OrderLines orderLines = new OrderLines(List.of(new OrderLine(coat, 1), new OrderLine(shirt, 2)));

        assertThat(orderLines.totalAmount()).isEqualTo(100_000);
    }

    @Test
    void 재고를_항목별_수량만큼_차감한다() {
        Product coat = aProduct().name("코트").stock(5).build();
        Product shirt = aProduct().name("셔츠").stock(10).build();
        OrderLines orderLines = new OrderLines(List.of(new OrderLine(coat, 2), new OrderLine(shirt, 3)));

        orderLines.decreaseStocks();

        assertThat(coat.getStock()).isEqualTo(3);
        assertThat(shirt.getStock()).isEqualTo(7);
    }
}