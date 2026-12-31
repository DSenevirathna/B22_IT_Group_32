package qa.automation.catalog;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import qa.automation.common.TestContext;
import qa.automation.common.TestData;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class CatalogApiSteps {
    private final TestContext ctx;
    private final CatalogTestData data;
    private int mainCategoryId;
    private int plantId;
    private final List<Integer> expectedPlantIds = new ArrayList<>();

    public CatalogApiSteps(TestContext ctx, CatalogTestData data) {
        this.ctx = ctx;
        this.data = data;
    }

    // ---- test data ----

    @Given("{int} new plants exist in the catalog")
    public void plantsExist(int count) {
        int subId = data.createSubCategory(data.createMainCategory());
        // created in reverse name order, so A-Z order cannot be just the order of creation
        for (int i = count; i >= 1; i--) {
            data.createPlant(subId, TestData.unique(String.format("Auto %02d ", i)), "12.5", "10");
        }
    }

    @Given("a plant with a unique Peace Lily name exists in the catalog")
    public void peaceLilyExists() {
        int subId = data.createSubCategory(data.createMainCategory());
        ctx.itemName = TestData.unique("Peace Lily ");
        data.createPlant(subId, ctx.itemName, "18.5", "10");
    }

    @Given("a catalog main category has a plant in each of its two sub-categories")
    public void mainCategoryWithPlants() {
        mainCategoryId = data.createMainCategory();
        for (int i = 0; i < 2; i++) {
            int subId = data.createSubCategory(mainCategoryId);
            expectedPlantIds.add(data.createPlant(subId, TestData.unique("Inside "), "12.5", "10"));
        }
    }

    @Given("another catalog main category also has a plant")
    public void otherMainCategoryWithPlant() {
        int subId = data.createSubCategory(data.createMainCategory());
        data.createPlant(subId, TestData.unique("Outside "), "12.5", "10");
    }

    @Given("a plant with stock {int} exists in the catalog")
    public void plantWithStock(int stock) {
        int subId = data.createSubCategory(data.createMainCategory());
        ctx.itemName = TestData.unique("Stock ");
        plantId = data.createPlant(subId, ctx.itemName, "18.5", String.valueOf(stock));
    }

    @Given("a plant with price {string} and stock {int} exists in the catalog")
    public void plantWithPriceAndStock(String price, int stock) {
        int subId = data.createSubCategory(data.createMainCategory());
        ctx.itemName = TestData.unique("Buy ");
        plantId = data.createPlant(subId, ctx.itemName, price, String.valueOf(stock));
    }

    // ---- requests ----

    @When("I request the catalog without any parameters")
    public void listDefault() { ctx.response = CatalogApi.list(Map.of()); }

    @When("I search the catalog API for part of that name in upper case")
    public void searchPartOfName() {
        String part = ctx.itemName.substring("Peace ".length()).toUpperCase();
        ctx.response = CatalogApi.list(Map.of("search", part));
    }

    @When("I filter the catalog API by the first main category")
    public void filterByMainCategory() {
        ctx.response = CatalogApi.list(Map.of("categoryId", mainCategoryId, "size", 100));
    }

    @When("I sort the catalog API by {string}")
    public void sortBy(String field) { ctx.response = CatalogApi.list(Map.of("sortBy", field)); }

    @When("I request the catalog details of that plant")
    public void detailsOfThatPlant() { ctx.response = CatalogApi.details(plantId); }

    @When("I request the catalog details of the plant with id {int}")
    public void detailsById(int id) { ctx.response = CatalogApi.details(id); }

    @When("I buy {int} of that catalog plant")
    public void buyThatPlant(int quantity) {
        ctx.response = CatalogApi.buy(ctx.token, plantId, quantity);
        data.trackPurchase(ctx.response);
    }

    @When("I buy {int} of that catalog plant without a token")
    public void buyWithoutToken(int quantity) {
        ctx.response = CatalogApi.buy(null, plantId, quantity);
        data.trackPurchase(ctx.response);
    }

    @When("I buy {int} of the catalog plant with id {int}")
    public void buyById(int quantity, int id) {
        ctx.response = CatalogApi.buy(ctx.token, id, quantity);
        data.trackPurchase(ctx.response);
    }

    @When("I request the buy page data of that catalog plant")
    public void buyPageData() { ctx.response = CatalogApi.buyInfo(ctx.token, plantId); }

    // ---- checks ----

    @Then("the catalog response should have page size {int} and contain {int} plants")
    public void pageSize(int size, int count) {
        ctx.response.then().body("data.size", equalTo(size)).body("data.content", hasSize(count));
    }

    @Then("the catalog plants should be in A-Z order by name")
    public void sortedByName() {
        List<String> names = ctx.response.jsonPath().getList("data.content.name");
        List<String> sorted = new ArrayList<>(names);
        sorted.sort(String.CASE_INSENSITIVE_ORDER);
        assertEquals(sorted, names, "The catalog is not in A-Z order");
    }

    @Then("only that plant should be returned by the catalog")
    public void onlyThatPlant() { ctx.response.then().body("data.content.name", contains(ctx.itemName)); }

    @Then("only the plants of the first main category should be returned by the catalog")
    public void onlyFirstCategoryPlants() {
        ctx.response.then().body("data.content.id", containsInAnyOrder(expectedPlantIds.toArray()));
    }

    @Then("the catalog details should show that plant with the stock label {string}")
    public void stockLabel(String label) {
        ctx.response.then().body("data.name", equalTo(ctx.itemName)).body("data.stockLabel", equalTo(label));
    }

    @Then("the catalog details should show the available quantity {int}")
    public void availableQuantity(int quantity) {
        ctx.response.then().body("data.availableQuantity", equalTo(quantity));
    }

    @Then("the catalog details should not show the available quantity")
    public void quantityHidden() { ctx.response.then().body("data.availableQuantity", nullValue()); }

    @Then("the catalog details should show that the plant cannot be bought")
    public void cannotBeBought() { ctx.response.then().body("data.canBuy", equalTo(false)); }

    @Then("the catalog purchase should have quantity {int} and total price {double}")
    public void purchaseTotal(int quantity, double total) {
        ctx.response.then().body("data.plantName", equalTo(ctx.itemName)).body("data.quantity", equalTo(quantity));
        assertEquals(total, ctx.response.jsonPath().getDouble("data.totalPrice"), "Wrong total price");
    }

    @Then("the available stock of that catalog plant should be {int}")
    public void availableStock(int stock) {
        CatalogApi.buyInfo(ctx.token, plantId).then().statusCode(200).body("data.availableStock", equalTo(stock));
    }
}
