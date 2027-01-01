package qa.automation.users;

import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import qa.automation.common.CommonApi;
import qa.automation.common.TestContext;
import qa.automation.common.TestData;
import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

public class UsersInactiveApiSteps {
    private final TestContext ctx;
    private String savedToken;
    private int purchaseId;

    public UsersInactiveApiSteps(TestContext ctx) { this.ctx = ctx; }

    // changes the status of the client "user"
    private Response change(String action) {
        String admin = CommonApi.adminToken();
        int id = given().header("Authorization", "Bearer " + admin)
                .queryParam("search", "user").queryParam("size", 100)
                .get("/api/admin/users")
                .then().statusCode(200)
                .extract().path("data.content.find { it.username == 'user' }.id");
        return given().header("Authorization", "Bearer " + admin)
                .patch("/api/admin/users/" + id + "/" + action);
    }

    private Response login(String password) {
        return given().contentType(ContentType.JSON)
                .body("""
                      {"username":"user","password":"%s"}
                      """.formatted(password))
                .post("/api/client/public/auth/login");
    }

    @Given("the client user is active and logged in with a saved token")
    public void activeAndLoggedIn() {
        change("activate");   // does nothing if already active
        savedToken = login("User@123").then().statusCode(200).extract().path("data.token");
    }

    @Given("user has bought a plant with the saved token")
    public void bought() {
        int plantId = UsersApi.createPlant(TestData.unique("Auto"));
        purchaseId = UsersApi.buy(savedToken, plantId).jsonPath().getInt("data.id");
    }

    @When("the admin changes user with {string}")
    public void adminChanges(String action) { ctx.response = change(action); }

    @When("the saved token is used to list purchases")
    public void listWithSaved() { ctx.response = UsersApi.myPurchases(savedToken); }

    @When("user tries to log in with password {string}")
    public void tryLogin(String password) { ctx.response = login(password); }

    @When("the new token is used to list purchases")
    public void listWithNew() {
        ctx.response = UsersApi.myPurchases(ctx.response.jsonPath().getString("data.token"));
    }

    @Then("no token should be returned")
    public void noToken() { assertNull(ctx.response.jsonPath().getString("data.token")); }

    @Then("the earlier purchase should be listed")
    public void listed() {
        assertTrue(ctx.response.jsonPath().getList("data.content.id", Integer.class).contains(purchaseId),
                "Purchase " + purchaseId + " is missing");
    }

    @After("@restore-user")
    public void restore() { change("activate"); }
}
