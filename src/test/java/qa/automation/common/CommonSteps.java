package qa.automation.common;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

public class CommonSteps {
    private final TestContext ctx;
    public CommonSteps(TestContext ctx) { this.ctx = ctx; }

    @Given("I am logged in to the Admin API as admin")
    public void adminApiLogin() { ctx.token = CommonApi.adminToken(); }

    @Given("I am logged in to the Client API as user")
    public void clientApiLogin() { ctx.token = CommonApi.clientToken(); }

    @Given("I am logged in to the Admin App as admin")
    public void adminAppLogin() { new BasePage(ctx.driver).adminLogin(); }

    @When("I call the health endpoint")
    public void health() { ctx.response = given().get("/api/health"); }

    @Then("the response status should be {int}")
    public void status(int code) { ctx.response.then().statusCode(code); }

    @Then("the message should be {string}")
    public void message(String msg) { ctx.response.then().body("message", equalTo(msg)); }

    @Then("the error for {string} should be {string}")
    public void error(String field, String msg) { ctx.response.then().body("errors." + field, equalTo(msg)); }

    @Then("the database status should be {string}")
    public void database(String s) { ctx.response.then().body("data.database", equalTo(s)); }

    @Then("I should see the text {string}")
    public void seeText(String text) { new BasePage(ctx.driver).waitForText(text); }
}