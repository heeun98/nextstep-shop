package nextstep.domain.product;

import nextstep.domain.common.BusinessRuleException;
import org.junit.jupiter.api.Test;

import static nextstep.fixture.ProductBuilder.aProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProductTest {

    @Test
    void 재고를_수량만큼_차감한다() {
        Product product = aProduct().stock(5).build();

        product.decreaseStock(3);

        assertThat(product.getStock()).isEqualTo(2);
    }

    @Test
    void 재고보다_많은_수량은_차감할_수_없다() {
        Product product = aProduct().name("코트").stock(2).build();

        assertThatThrownBy(() -> product.decreaseStock(3))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("재고가 부족합니다: 코트");
    }
}