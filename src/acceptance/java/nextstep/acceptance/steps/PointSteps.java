package nextstep.acceptance.steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.restassured.response.ExtractableResponse;
import io.restassured.response.Response;
import nextstep.acceptance.support.PointApi;
import nextstep.acceptance.support.ScenarioContext;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;

public class PointSteps {

    private final ScenarioContext context;
    private final JdbcTemplate jdbcTemplate;

    public PointSteps(ScenarioContext context, JdbcTemplate jdbcTemplate) {
        this.context = context;
        this.jdbcTemplate = jdbcTemplate;
    }

    /** 포인트 지급 API는 없다(범위 밖) — Given에서는 DB에 직접 저장한다. */
    @Given("{string}는 {int}포인트를 가지고 있다")
    public void 포인트를_가지고_있다(String 회원_이름, int 포인트) {
        jdbcTemplate.update("UPDATE member SET points = ? WHERE id = ?", 포인트, context.회원(회원_이름));
    }

    @Then("주문이 거절된다")
    public void 주문이_거절된다() {
        assertThat(context.response.statusCode()).as("주문 응답").isEqualTo(400);
        assertThat(context.response.jsonPath().getString("message")).as("거절 사유").isNotBlank();
    }

    @Then("사용한 포인트는 {int}포인트이다")
    public void 사용한_포인트(int 포인트) {
        assertThat(context.response.statusCode()).as("주문 응답").isEqualTo(200);
        assertThat(context.response.jsonPath().getInt("usedPoints")).as("사용한 포인트").isEqualTo(포인트);
    }

    @Then("적립된 포인트는 {int}포인트이다")
    public void 적립된_포인트(int 포인트) {
        assertThat(context.response.statusCode()).as("주문 응답").isEqualTo(200);
        assertThat(context.response.jsonPath().getInt("earnedPoints")).as("적립 포인트").isEqualTo(포인트);
    }

    @Then("{string}의 보유 포인트는 {int}포인트이다")
    public void 보유_포인트(String 회원_이름, int 포인트) {
        ExtractableResponse<Response> response = PointApi.보유_포인트를_조회한다(context.회원(회원_이름));
        assertThat(response.statusCode()).as("포인트 조회 응답").isEqualTo(200);
        assertThat(response.jsonPath().getInt("points")).as("보유 포인트").isEqualTo(포인트);
    }
}