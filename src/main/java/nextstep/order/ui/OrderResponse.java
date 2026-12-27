package nextstep.order.ui;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class OrderResponse {

    private int total;
    private int usedPoints;
    private int earnedPoints;
}
