package qa.automation.users;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.http.ContentType;
import qa.automation.common.CommonApi;
import qa.automation.common.TestContext;
import qa.automation.common.TestData;
import qa.automation.plant.PlantApi;
import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

public class MyPurchasesUiSteps {
    private final TestContext ctx;
    private String plantName;
    private int plantId, categoryId;

    public MyPurchasesUiSteps(TestContext ctx) { this.ctx = ctx; }

    private MyPurchasesPage page() { return new MyPurchasesPage(ctx.driver); }

    private void buy(String token, int plant, int quantity) {
        given().header("Authorization", "Bearer " + token).contentType(ContentType.JSON)
                .body("""
                      {"plantId":%d,"quantity":%d}
                      """.formatted(plant, quantity))
                .post("/api/client/purchases").then().statusCode(201);
    }

    private void logInAndOpen(String username, String password) {
        new UsersUiPage(ctx.driver).clientLogin(username, password);
        page().openPurchases();
    }

    @Given("buyer03 has two purchases and user has one")
    public void bothClientsBuy() {
        String buyer = UsersApi.token("buyer03");
        int own = UsersApi.createPlant(TestData.unique("Auto"));
        buy(buyer, own, 1);
        buy(buyer, own, 2);
        plantName = TestData.unique("Other");
        buy(CommonApi.clientToken(), UsersApi.createPlant(plantName), 1);
    }

    @When("buyer03 logs in and opens My Purchases")
    public void buyerOpens() { logInAndOpen("buyer03", UsersApi.PASSWORD); }

    @When("user logs in and opens My Purchases")
    public void userOpens() { logInAndOpen("user", "User@123"); }

    @Then("the other client's purchase should not be listed")
    public void notListed() {
        assertTrue(page().rows().stream().noneMatch(r -> r.get(0).equals(plantName)),
                "Another client's purchase is shown: " + plantName);
    }

    @Then("each row should have total equal to unit price times quantity")
    public void totals() {
        for (var r : page().rows()) {
            assertEquals(MyPurchasesPage.number(r.get(1)) * MyPurchasesPage.number(r.get(2)),
                    MyPurchasesPage.number(r.get(3)), 0.001, "Wrong total: " + r);
        }
    }

    @Then("My Purchases should be newest first")
    public void newestFirst() {
        assertTrue(page().sorted("Purchase Date", "desc"), "Not newest first: " + page().rows());
    }

    @Then("no edit or cancel action should be offered")
    public void noActions() { assertEquals(0, page().tableActions()); }

    // a heading may need two clicks to reach the wanted direction
    @Then("the My Purchases heading {string} should sort {string} and {string}")
    public void sorting(String column, String first, String second) {
        for (String direction : new String[] { first, second }) {
            page().clickHeading(column);
            if (page().becomesSorted(column, direction, 3)) continue;
            page().clickHeading(column);
            assertTrue(page().becomesSorted(column, direction, 10), column + " " + direction + " failed");
        }
    }

    @Given("user has bought 2 of a new plant priced 10")
    public void boughtAtTen() {
        String admin = CommonApi.adminToken();
        categoryId = TestData.createSubCategory(admin);
        plantName = TestData.unique("Rose");
        plantId = PlantApi.create(admin, categoryId, plantName, "10", "10")
                .then().statusCode(201).extract().path("data.id");
        buy(CommonApi.clientToken(), plantId, 2);
    }

    @Given("the price of that new plant is changed to 15")
    public void priceChanged() {
        PlantApi.update(CommonApi.adminToken(), plantId, categoryId, plantName, "15", "8")
                .then().statusCode(200);
    }

    @When("user buys 1 more of that new plant")
    public void buyOneMore() {
        buy(CommonApi.clientToken(), plantId, 1);
        page().openPurchases();
    }

    @Then("the screen should list that plant with quantity {int}, unit price {int} and total {int}")
    public void listedWith(int quantity, int unit, int total) {
        var row = page().row(plantName, quantity);
        assertEquals(unit, MyPurchasesPage.number(row.get(2)), 0.001);
        assertEquals(total, MyPurchasesPage.number(row.get(3)), 0.001);
    }

    @When("a newly registered client logs in and opens My Purchases")
    public void newClientOpens() {
        String username = UsersApi.registerClient();
        new UsersUiPage(ctx.driver).clientLogin(username, UsersApi.PASSWORD);
        page().open("/client/purchases");
    }

    @Then("the screen should say {string}")
    public void says(String text) { page().waitForText(text); }

    @When("a guest opens My Purchases directly")
    public void guestOpens() { page().open("/client/purchases"); }

    @Then("the Client login page should be shown")
    public void loginShown() { page().waitForPath("/client/login"); }

    @When("the guest signs in as user on that page")
    public void signIn() { page().signIn("user", "User@123"); }

    @Then("the client should be returned to My Purchases")
    public void returned() { page().waitForPath("/client/purchases"); }
}
