package nextstep.acceptance.steps;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nextstep.acceptance.support.OrderApi;
import nextstep.acceptance.support.ProductApi;
import nextstep.acceptance.support.ScenarioContext;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class OrderSteps {

    private final ScenarioContext context;

    public OrderSteps(ScenarioContext context) {
        this.context = context;
    }

    @When("{string}(이)(가) {string} {int}개를 주문한다")
    public void 주문한다(String 회원_이름, String 상품_이름, int 수량) {
        주문한다(회원_이름, 상품_이름, 수량, null);
    }

    @When("{string}(이)(가) 쿠폰 {string}(으)로 {string} {int}개를 주문한다")
    public void 쿠폰으로_주문한다(String 회원_이름, String 쿠폰_코드, String 상품_이름, int 수량) {
        주문한다(회원_이름, 상품_이름, 수량, 쿠폰_코드);
    }

    @When("{string}(이)(가) {int}포인트를 사용해 {string} {int}개를 주문한다")
    public void 포인트를_사용해_주문한다(String 회원_이름, int 사용_포인트, String 상품_이름, int 수량) {
        Long 상품_id = ProductApi.이름으로_id를_찾는다(상품_이름);
        context.response = OrderApi.주문한다(context.회원(회원_이름), List.of(상품_id), List.of(수량), null, 사용_포인트);
    }

    @Then("결제 금액은 {int}원이다")
    public void 결제_금액(int 금액) {
        assertThat(context.response.statusCode()).as("주문 응답").isEqualTo(200);
        assertThat(context.response.jsonPath().getInt("total")).as("결제 금액").isEqualTo(금액);
    }

    private void 주문한다(String 회원_이름, String 상품_이름, int 수량, String 쿠폰_코드) {
        Long 상품_id = ProductApi.이름으로_id를_찾는다(상품_이름);
        context.response = OrderApi.주문한다(context.회원(회원_이름), List.of(상품_id), List.of(수량), 쿠폰_코드);
    }
}
