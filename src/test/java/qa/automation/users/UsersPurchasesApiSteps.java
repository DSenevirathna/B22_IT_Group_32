package qa.automation.users;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import qa.automation.common.CommonApi;
import qa.automation.common.TestContext;
import qa.automation.common.TestData;
import qa.automation.plant.PlantApi;
import java.text.Collator;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

public class UsersPurchasesApiSteps {
    private final TestContext ctx;
    private int plantId, categoryId, firstId, secondId;
    private String plantName;

    public UsersPurchasesApiSteps(TestContext ctx) { this.ctx = ctx; }

    private RequestSpecification auth(String token) {
        return given().header("Authorization", "Bearer " + token);
    }

    private int buy(int plant, int quantity) {
        return auth(ctx.token).contentType(ContentType.JSON)
                .body("""
                      {"plantId":%d,"quantity":%d}
                      """.formatted(plant, quantity))
                .post("/api/client/purchases")
                .then().statusCode(201).extract().path("data.id");
    }

    @When("My Purchases is requested with token {string}")
    public void withToken(String token) {
        ctx.response = auth(token).get("/api/client/purchases");
    }

    @When("My Purchases is requested with the logged-in token")
    public void withLoggedInToken() { withToken(ctx.token); }

    @Given("the client has three different purchases")
    public void threePurchases() {
        for (int quantity = 1; quantity <= 3; quantity++) {
            buy(UsersApi.createPlant(TestData.unique("Auto")), quantity);
        }
    }

    @When("purchases are sorted by {string} {string}")
    public void sortBy(String field, String direction) {
        ctx.response = auth(ctx.token).queryParam("sortBy", field).queryParam("sortDir", direction)
                .queryParam("size", 100).get("/api/client/purchases");
    }

    @Then("the purchases should be ordered by {string} {string}")
    public void ordered(String field, String direction) {
        List<Map<String, Object>> rows = ctx.response.jsonPath().getList("data.content");
        assertTrue(rows.size() >= 3, "Fewer than 3 purchases returned");
        Collator names = Collator.getInstance(Locale.ENGLISH);
        names.setStrength(Collator.SECONDARY);
        Comparator<Map<String, Object>> order = field.equals("plantName")
                ? (a, b) -> names.compare(a.get(field).toString(), b.get(field).toString())
                : Comparator.comparingDouble(row -> ((Number) row.get(field)).doubleValue());
        if (direction.equals("desc")) order = order.reversed();
        for (int i = 1; i < rows.size(); i++) {
            assertTrue(order.compare(rows.get(i - 1), rows.get(i)) <= 0,
                    "Wrong order: " + rows.get(i - 1).get(field) + " before " + rows.get(i).get(field));
        }
    }

    @When("purchases are requested with {string} set to {string}")
    public void withParameter(String name, String value) {
        ctx.response = auth(ctx.token).queryParam(name, value).get("/api/client/purchases");
    }

    @Given("the client bought 2 of a plant priced 10")
    public void boughtAtTen() {
        String admin = CommonApi.adminToken();
        categoryId = TestData.createSubCategory(admin);
        plantName = TestData.unique("Rose");
        plantId = PlantApi.create(admin, categoryId, plantName, "10", "10")
                .then().statusCode(201).extract().path("data.id");
        firstId = buy(plantId, 2);
    }

    @When("the admin changes that plant's price to 15")
    public void changePrice() {
        ctx.response = PlantApi.update(CommonApi.adminToken(), plantId, categoryId, plantName, "15", "8");
    }

    @When("the client buys 1 more of that plant")
    public void buyMore() { secondId = buy(plantId, 1); }

    @Then("the first purchase should show unit price {int} and total {int}")
    public void firstPrice(int unit, int total) { check(firstId, unit, total); }

    @Then("the second purchase should show unit price {int} and total {int}")
    public void secondPrice(int unit, int total) { check(secondId, unit, total); }

    private void check(int id, int unit, int total) {
        Response list = UsersApi.myPurchases(ctx.token);
        String row = "data.content.find { it.id == " + id + " }.";
        assertEquals(unit, list.jsonPath().getDouble(row + "unitPrice"), 0.001);
        assertEquals(total, list.jsonPath().getDouble(row + "totalPrice"), 0.001);
    }
}
