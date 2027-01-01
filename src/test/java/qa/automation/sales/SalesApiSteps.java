package qa.automation.sales;

import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import qa.automation.common.TestContext;
import qa.automation.common.TestData;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class SalesApiSteps {
    private static final ZoneId SRI_LANKA = ZoneId.of("Asia/Colombo");

    private final TestContext ctx;
    private final Map<Integer, String> createdPlants = new LinkedHashMap<>();   // id -> name
    private Integer subCategoryId;
    private int plantId;
    private int saleId;
    private LocalDate soldDay;
    private int plantsBefore;
    private int lowStockBefore;

    public SalesApiSteps(TestContext ctx) { this.ctx = ctx; }

    // ---------- test data ----------

    @Given("a plant for sale with price {string} and stock {int}")
    public void plantForSale(String price, int stock) {
        if (subCategoryId == null) subCategoryId = TestData.createSubCategory(ctx.token);
        ctx.itemName = TestData.unique("Sale");
        plantId = SalesApi.createPlant(ctx.token, subCategoryId, ctx.itemName, price, stock)
                .then().statusCode(201).body("data.quantity", equalTo(stock))
                .extract().path("data.id");
        createdPlants.put(plantId, ctx.itemName);
    }

    @Given("plants for sale with stock {int}, {int} and {int}")
    public void plantsForSale(int first, int second, int third) {
        for (int stock : new int[] {first, second, third}) plantForSale("100.00", stock);
    }

    @Given("{int} unit(s) of the plant for sale has/have already been sold")
    public void alreadySold(int quantity) {
        JsonPath sale = SalesApi.sell(ctx.token, plantId, quantity).then().statusCode(201).extract().jsonPath();
        saleId = sale.getInt("data.id");
        soldDay = Instant.parse(sale.getString("data.soldDate")).atZone(SRI_LANKA).toLocalDate();
    }

    @Given("that sale has already been deleted")
    public void alreadyDeleted() {
        SalesApi.delete(ctx.token, saleId).then().statusCode(200);
    }

    @Given("the plant counts on the dashboard are known")
    public void knownDashboardCounts() {
        JsonPath summary = SalesApi.dashboardSummary(ctx.token).then().statusCode(200).extract().jsonPath();
        plantsBefore = summary.getInt("data.plants.total");
        lowStockBefore = summary.getInt("data.plants.lowStock");
    }

    // ---------- actions ----------

    @When("I sell {int} unit(s) of the plant for sale")
    public void sell(int quantity) {
        ctx.response = SalesApi.sell(ctx.token, plantId, quantity);
    }

    @When("I try to sell a decimal quantity of {double} of the plant for sale")
    public void sellDecimal(double quantity) {
        ctx.response = SalesApi.sell(ctx.token, plantId, quantity);
    }

    @When("I sell the plant for sale with the quantity written twice")
    public void sellWithQuantityTwice() {
        ctx.response = SalesApi.sellWithQuantityTwice(ctx.token, plantId, 1);
    }

    @When("I delete that sale")
    public void deleteSale() {
        ctx.response = SalesApi.delete(ctx.token, saleId);
    }

    @When("I list the sales made on the Sri Lanka date of that sale")
    public void listSalesOfThatDay() {
        ctx.response = salesOfPlantOn(soldDay);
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

    @Then("the sale should be recorded for {string} with quantity {int}, unit price {string} and total price {string}")
    public void saleRecorded(String customer, int quantity, String unitPrice, String totalPrice) {
        JsonPath sale = ctx.response.then().body("success", equalTo(true)).extract().jsonPath();
        assertEquals(plantId, sale.getInt("data.plantId"), "plant of the sale");
        assertEquals(customer, sale.getString("data.customer"), "customer");
        assertEquals(quantity, sale.getInt("data.quantity"), "quantity");
        assertEquals(Double.parseDouble(unitPrice), sale.getDouble("data.unitPrice"), 0.001, "unit price");
        assertEquals(Double.parseDouble(totalPrice), sale.getDouble("data.totalPrice"), 0.001, "total price");
    }

    @Then("the remaining stock of the plant for sale should be {int}")
    public void remainingStock(int stock) {
        SalesApi.getPlant(ctx.token, plantId).then().statusCode(200).body("data.quantity", equalTo(stock));
    }

    @Then("the plant for sale should have no sales")
    public void noSales() {
        assertEquals(List.of(), saleIdsOf(plantId, ctx.itemName), "sales of the plant");
    }

    @Then("that sale should be in the sales list")
    public void saleListed() {
        ctx.response.then().body("data.content.id", hasItem(saleId));
    }

    @Then("that sale should not be listed for the day before or the day after")
    public void saleNotListedOnOtherDays() {
        for (LocalDate day : List.of(soldDay.minusDays(1), soldDay.plusDays(1))) {
            salesOfPlantOn(day).then().statusCode(200).body("data.content.id", not(hasItem(saleId)));
        }
    }

    @Then("the dashboard should count {int} more plants and {int} more plants with low stock")
    public void dashboardCounts(int morePlants, int moreLowStock) {
        JsonPath summary = ctx.response.jsonPath();
        assertEquals(plantsBefore + morePlants, summary.getInt("data.plants.total"), "total plants");
        assertEquals(lowStockBefore + moreLowStock, summary.getInt("data.plants.lowStock"), "low stock plants");
    }

    // ---------- cleanup ----------

    // removes only what this scenario created: sales first, then plants, then categories
    @After("@sm")
    public void removeSalesTestData() {
        createdPlants.forEach((id, name) -> {
            for (int sale : saleIdsOf(id, name)) SalesApi.delete(ctx.token, sale).then().statusCode(200);
            SalesApi.deletePlant(ctx.token, id).then().statusCode(200);
        });
        if (subCategoryId == null) return;
        int mainCategoryId = SalesApi.getCategory(ctx.token, subCategoryId)
                .then().statusCode(200).extract().path("data.parentId");
        SalesApi.deleteCategory(ctx.token, subCategoryId).then().statusCode(200);
        SalesApi.deleteCategory(ctx.token, mainCategoryId).then().statusCode(200);
    }

    private Response salesOfPlantOn(LocalDate day) {
        return SalesApi.list(ctx.token, Map.of("search", ctx.itemName,
                "soldFrom", day.toString(), "soldTo", day.toString()));
    }

    private List<Integer> saleIdsOf(int plant, String plantName) {
        return SalesApi.list(ctx.token, Map.of("search", plantName, "size", 100))
                .then().statusCode(200).extract().path("data.content.findAll { it.plantId == " + plant + " }.id");
    }
}
