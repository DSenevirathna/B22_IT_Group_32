package qa.automation.users;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import qa.automation.common.TestContext;
import qa.automation.common.TestData;

public class UsersApiSteps {
    private final TestContext ctx;
    private int ownPurchaseId;

    public UsersApiSteps(TestContext ctx) { this.ctx = ctx; }

    @Given("two new clients have each bought one plant")
    public void twoClientsBuy() {
        int plantId = UsersApi.createPlant(TestData.unique("Auto"));
        ownPurchaseId = UsersApi.buy(qa.automation.common.CommonApi.clientToken(), plantId)
                .jsonPath().getInt("data.id");   // bought by "user"
        ctx.token = UsersApi.token("buyer03");
        UsersApi.buy(ctx.token, plantId);
    }

    @When("the second client requests their purchases")
    public void requestPurchases() { ctx.response = UsersApi.myPurchases(ctx.token); }

    @Then("only the second client's own purchase should be returned")
    public void onlyOwn() {
        ctx.response.then().body("data.content.id",
                org.hamcrest.Matchers.not(org.hamcrest.Matchers.hasItem(ownPurchaseId)));
    }
        @When("I request My Purchases without a token")
    public void guestPurchases() {
        ctx.response = io.restassured.RestAssured.given().get("/api/client/purchases");
    }
}
