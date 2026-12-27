package nextstep.acceptance.steps;

import io.cucumber.java.en.Then;
import io.restassured.response.ExtractableResponse;
import io.restassured.response.Response;
import nextstep.acceptance.support.PointApi;
import nextstep.acceptance.support.ScenarioContext;

import static org.assertj.core.api.Assertions.assertThat;

public class PointSteps {

    private final ScenarioContext context;

    public PointSteps(ScenarioContext context) {
        this.context = context;
    }

    @Then("{string}의 보유 포인트는 {int}포인트이다")
    public void 보유_포인트(String 회원_이름, int 포인트) {
        ExtractableResponse<Response> response = PointApi.보유_포인트를_조회한다(context.회원(회원_이름));
        assertThat(response.statusCode()).as("포인트 조회 응답").isEqualTo(200);
        assertThat(response.jsonPath().getInt("points")).as("보유 포인트").isEqualTo(포인트);
    }
}