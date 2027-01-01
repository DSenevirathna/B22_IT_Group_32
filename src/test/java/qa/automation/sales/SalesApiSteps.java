package qa.automation.sales;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.path.json.JsonPath;
import io.restassured.path.json.config.JsonPathConfig;
import io.restassured.path.json.config.JsonPathConfig.NumberReturnType;
import io.restassured.response.Response;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import qa.automation.common.CommonApi;
import qa.automation.common.TestContext;
import qa.automation.common.TestData;
import qa.automation.sales.SalesContext.Plant;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class SalesApiSteps {
    private final TestContext ctx;
    private final SalesContext sales;

    public SalesApiSteps(TestContext ctx, SalesContext sales) {
        this.ctx = ctx;
        this.sales = sales;
    }

    // ---------- test data ----------

    private Plant createPlant(String name, String price, int stock) {
        if (sales.subCategoryId == null) sales.subCategoryId = TestData.createSubCategory(ctx.token);
        int id = SalesApi.createPlant(ctx.token, sales.subCategoryId, name, price, stock)
                .then().statusCode(201).body("data.quantity", equalTo(stock))
                .extract().path("data.id");
        return new Plant(id, name);
    }

    @Given("a plant for sale with price {string} and stock {int}")
    public void plantForSale(String price, int stock) {
        sales.plant = createPlant(TestData.unique("Sale"), price, stock);
        sales.plants.put(sales.plant.name(), sales.plant);
    }

    // "Snake Plant" is created as "Snake12345678 Plant", so its name is unique
    @Given("these plants are for sale:")
    public void namedPlantsForSale(DataTable table) {
        String number = TestData.unique("");
        for (Map<String, String> row : table.asMaps()) {
            String[] words = row.get("plant").split(" ", 2);
            String name = words[0] + number + (words.length > 1 ? " " + words[1] : "");
            sales.plants.put(row.get("plant"), createPlant(name, row.get("price"), Integer.parseInt(row.get("stock"))));
        }
    }

    @Given("{int} unit(s) of the plant for sale has/have already been sold")
    public void alreadySold(int quantity) {
        JsonPath sale = SalesApi.sell(ctx.token, sales.plant.id(), quantity)
                .then().statusCode(201).extract().jsonPath();
        sales.saleId = sale.getInt("data.id");
        sales.soldAt = Instant.parse(sale.getString("data.soldDate"));
    }

    @Given("{int} sales of 1 unit of the plant for sale have already been made")
    public void salesAlreadyMade(int count) {
        for (int i = 0; i < count; i++) alreadySold(1);
    }

    @Given("the Admin has sold {int} unit(s) of {string}")
    public void adminHasSold(int quantity, String plant) {
        SalesApi.sell(ctx.token, sales.plants.get(plant).id(), quantity).then().statusCode(201);
    }

    @Given("the Client has bought {int} unit(s) of {string}")
    public void clientHasBought(int quantity, String plant) {
        SalesApi.buyAsClient(CommonApi.clientToken(), sales.plants.get(plant).id(), quantity).then().statusCode(201);
    }

    @Given("that sale has already been deleted")
    public void alreadyDeleted() {
        SalesApi.delete(ctx.token, sales.saleId).then().statusCode(200);
    }

    @Given("the price of the plant for sale has since changed to {string}")
    public void priceChanged(String price) {
        int stock = SalesApi.getPlant(ctx.token, sales.plant.id()).then().statusCode(200).extract().path("data.quantity");
        SalesApi.updatePlant(ctx.token, sales.plant.id(), sales.subCategoryId, sales.plant.name(), price, stock)
                .then().statusCode(200);
    }

    @Given("the current dashboard summary is known")
    public void knownDashboardSummary() {
        sales.dashboardBefore = exactJson(SalesApi.dashboardSummary(ctx.token));
    }

    // ---------- actions ----------

    @When("I sell {int} unit(s) of the plant for sale")
    public void sell(int quantity) {
        ctx.response = SalesApi.sell(ctx.token, sales.plant.id(), quantity);
    }

    @When("I try to sell a decimal quantity of {double} of the plant for sale")
    public void sellDecimal(double quantity) {
        ctx.response = SalesApi.sell(ctx.token, sales.plant.id(), quantity);
    }

    @When("I sell the plant for sale with the quantity written twice")
    public void sellWithQuantityTwice() {
        ctx.response = SalesApi.sellWithQuantityTwice(ctx.token, sales.plant.id(), 1);
    }

    @When("I try to sell {int} unit(s) without naming a plant")
    public void sellWithoutPlant(int quantity) {
        ctx.response = SalesApi.sellWithoutPlant(ctx.token, quantity);
    }

    @When("I try to sell {int} unit(s) of the plant with the ID {string}")
    public void sellPlantWithId(int quantity, String plantId) {
        ctx.response = SalesApi.sellPlantWithId(ctx.token, plantId, quantity);
    }

    @When("I delete that sale")
    public void deleteSale() {
        ctx.response = SalesApi.delete(ctx.token, sales.saleId);
    }

    @When("I search the sales for the plant for sale")
    public void searchSales() {
        ctx.response = SalesApi.list(ctx.token, Map.of("search", sales.plant.name()));
    }

    @When("I list the sales made on the Sri Lanka date of that sale")
    public void listSalesOfThatDay() {
        ctx.response = salesOfPlantOn(sales.soldDay());
    }

    @When("I list the sales sold from {string}")
    public void listSalesFrom(String from) {
        ctx.response = SalesApi.list(ctx.token, Map.of("soldFrom", from));
    }

    @When("I list the sales sold from {string} to {string}")
    public void listSalesBetween(String from, String to) {
        ctx.response = SalesApi.list(ctx.token, Map.of("soldFrom", from, "soldTo", to));
    }

    @When("I request the dashboard summary")
    public void requestDashboard() {
        ctx.response = SalesApi.dashboardSummary(ctx.token);
    }

    // ---------- checks ----------

    @Then("the sales API should report a {word}")
    public void reportsResult(String result) {
        ctx.response.then().body("success", equalTo(result.equals("success")));
    }

    @Then("the sale should be recorded for {string} with quantity {int}, unit price {string} and total price {string}")
    public void saleRecorded(String customer, int quantity, String unitPrice, String totalPrice) {
        JsonPath sale = ctx.response.then().body("success", equalTo(true)).extract().jsonPath();
        assertEquals(sales.plant.id(), sale.getInt("data.plantId"), "plant of the sale");
        assertEquals(customer, sale.getString("data.customer"), "customer");
        assertEquals(quantity, sale.getInt("data.quantity"), "quantity");
        assertEquals(Double.parseDouble(unitPrice), sale.getDouble("data.unitPrice"), 0.001, "unit price");
        assertEquals(Double.parseDouble(totalPrice), sale.getDouble("data.totalPrice"), 0.001, "total price");
    }

    @Then("the remaining stock of the plant for sale should be {int}")
    public void remainingStock(int stock) {
        SalesApi.getPlant(ctx.token, sales.plant.id()).then().statusCode(200).body("data.quantity", equalTo(stock));
    }

    @Then("the plant for sale should have no sales")
    public void noSales() {
        assertEquals(List.of(), saleIdsOf(sales.plant), "sales of the plant");
    }

    @Then("the response should contain no sale data")
    public void noData() {
        ctx.response.then().body("$", not(hasKey("data")));
    }

    @Then("that sale should be in the sales list with its sold date in UTC")
    public void saleListed() {
        ctx.response.then().body("data.content.id", hasItem(sales.saleId))
                .body("data.content.find { it.id == " + sales.saleId + " }.soldDate", endsWith("Z"));
    }

    @Then("that sale should not be listed for the day before or the day after")
    public void saleNotListedOnOtherDays() {
        for (LocalDate day : List.of(sales.soldDay().minusDays(1), sales.soldDay().plusDays(1))) {
            salesOfPlantOn(day).then().statusCode(200).body("data.content.id", not(hasItem(sales.saleId)));
        }
    }

    @Then("that sale should still have unit price {string} and total price {string}")
    public void saleKeepsItsPrice(String unitPrice, String totalPrice) {
        String sale = "data.content.find { it.id == " + sales.saleId + " }";
        JsonPath response = ctx.response.jsonPath();
        assertEquals(Double.parseDouble(unitPrice), response.getDouble(sale + ".unitPrice"), 0.001, "unit price");
        assertEquals(Double.parseDouble(totalPrice), response.getDouble(sale + ".totalPrice"), 0.001, "total price");
    }

    @Then("the dashboard should count {int} more plants and {int} more plants with low stock")
    public void dashboardCounts(int morePlants, int moreLowStock) {
        JsonPath before = sales.dashboardBefore;
        JsonPath now = ctx.response.jsonPath();
        assertEquals(before.getInt("data.plants.total") + morePlants, now.getInt("data.plants.total"), "total plants");
        assertEquals(before.getInt("data.plants.lowStock") + moreLowStock, now.getInt("data.plants.lowStock"),
                "low stock plants");
    }

    // ---------- cleanup ----------

    // removes only what this scenario created: sales first, then plants, then categories
    @After("@sm")
    public void removeSalesTestData() {
        for (Plant plant : sales.plants.values()) {
            for (int sale : saleIdsOf(plant)) SalesApi.delete(ctx.token, sale).then().statusCode(200);
            SalesApi.deletePlant(ctx.token, plant.id()).then().statusCode(200);
        }
        if (sales.subCategoryId == null) return;
        int mainCategoryId = SalesApi.getCategory(ctx.token, sales.subCategoryId)
                .then().statusCode(200).extract().path("data.parentId");
        SalesApi.deleteCategory(ctx.token, sales.subCategoryId).then().statusCode(200);
        SalesApi.deleteCategory(ctx.token, mainCategoryId).then().statusCode(200);
    }

    // ---------- helpers ----------

    // reads decimals exactly: by default REST Assured rounds large amounts such as the total revenue
    private static JsonPath exactJson(Response response) {
        return response.then().statusCode(200).extract()
                .jsonPath(JsonPathConfig.jsonPathConfig().numberReturnType(NumberReturnType.BIG_DECIMAL));
    }

    private Response salesOfPlantOn(LocalDate day) {
        return SalesApi.list(ctx.token, Map.of("search", sales.plant.name(),
                "soldFrom", day.toString(), "soldTo", day.toString()));
    }

    private List<Integer> saleIdsOf(Plant plant) {
        return SalesApi.list(ctx.token, Map.of("search", plant.name(), "size", 100))
                .then().statusCode(200).extract().path("data.content.findAll { it.plantId == " + plant.id() + " }.id");
    }
}
