package qa.automation.users;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import qa.automation.common.CommonApi;
import qa.automation.common.TestContext;
import java.util.Base64;
import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

public class UsersStatusApiSteps {
    private final TestContext ctx;
    private String username;
    private int userId;

    public UsersStatusApiSteps(TestContext ctx) { this.ctx = ctx; }

    private Response find(String token) {
        return given().header("Authorization", "Bearer " + token)
                .queryParam("search", username).get("/api/admin/users");
    }

    private Response change(String token, String action, String id) {
        return given().header("Authorization", "Bearer " + token)
                .patch("/api/admin/users/" + id + "/" + action);
    }

    @Given("a fresh client account that is {string}")
    public void freshClient(String status) {
        username = UsersApi.registerClient();
        String admin = CommonApi.adminToken();
        userId = find(admin).jsonPath().getInt("data.content[0].id");
        if (status.equals("INACTIVE")) {
            change(admin, "deactivate", String.valueOf(userId)).then().statusCode(200);
        }
    }

    @When("the admin sends {string} for that client")
    public void forClient(String action) {
        ctx.response = change(ctx.token, action, String.valueOf(userId));
    }

    @When("the admin sends {string} for user id {string}")
    public void forId(String action, String id) {
        ctx.response = change(ctx.token, action, id);
    }

    @When("the admin sends {string} for the admin account")
    public void forAdmin(String action) {
        // the token's "sub" value is the logged-in account's id
        String payload = new String(Base64.getUrlDecoder().decode(ctx.token.split("\\.")[1]));
        ctx.response = change(ctx.token, action, JsonPath.from(payload).getString("sub"));
    }

    @Then("that client should be listed as {string}")
    public void listedAs(String status) {
        assertEquals(status, find(ctx.token).jsonPath().getString("data.content[0].status"));
    }
}
