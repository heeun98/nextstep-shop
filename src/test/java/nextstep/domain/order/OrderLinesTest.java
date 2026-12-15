package nextstep.domain.order;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class OrderLinesTest {

    @Test
    void 주문_금액_합계는_항목별_금액의_합이다() {
        OrderLines orderLines = new OrderLines(List.of(
                new OrderLine("코트", 60_000, 1),
                new OrderLine("셔츠", 20_000, 2)
        ));

        assertThat(orderLines.totalAmount()).isEqualTo(100_000);
    }
}