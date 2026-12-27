package nextstep.order.ui;

import lombok.RequiredArgsConstructor;
import nextstep.order.application.OrderResult;
import nextstep.order.application.OrderService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public OrderResponse order(@RequestBody OrderRequest request) {
        OrderResult result = orderService.order(request.toCommand());
        return new OrderResponse(result.total(), result.usedPoints(), result.earnedPoints());
    }
}
