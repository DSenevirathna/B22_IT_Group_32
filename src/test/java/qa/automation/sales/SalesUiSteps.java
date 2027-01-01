package qa.automation.sales;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.path.json.JsonPath;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import qa.automation.common.Config;
import qa.automation.common.TestContext;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SalesUiSteps {
    private static final DateTimeFormatter PAGE_DATE =
            DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale.ENGLISH).withZone(SalesContext.SRI_LANKA);

    private final TestContext ctx;
    private final SalesContext sales;

    public SalesUiSteps(TestContext ctx, SalesContext sales) {
        this.ctx = ctx;
        this.sales = sales;
    }

    private SalesPages pages() { return new SalesPages(ctx.driver); }

    // ---------- Sell Plant page ----------

    @Given("{string} is the only plant the Sell Plant page receives")
    public void onlyPlant(String plant) {
        pages().receiveOnlyPlant(sales.nameOf(plant));
    }

    @When("I open the Sell Plant page")
    public void openSellPage() {
        pages().openSellPage();
    }

    @When("I open the Sell Plant page from the sales list")
    public void openSellPageFromList() {
        pages().openSellPageFromList();
    }

    @When("I enter a sale of {int} unit(s) of the plant for sale on the Sell Plant page")
    public void enterSale(int quantity) {
        pages().enterSale(sales.plant.name(), quantity);
    }

    @When("I sell {int} unit(s) of the plant for sale on the Sell Plant page")
    public void sellOnPage(int quantity) {
        pages().sellPlant(sales.plant.name(), quantity);
    }

    @When("I sell {int} unit(s) on the Sell Plant page without selecting a plant")
    public void sellWithoutPlant(int quantity) {
        pages().sellWithoutPlant(quantity);
    }

    @Then("I should be on the Sell Plant page")
    public void onSellPage() {
        assertEquals("/admin/sales/new", pages().currentPath());
    }

    @Then("the sale form should be empty, with {string} in the Plant dropdown")
    public void emptyForm(String option) {
        assertEquals(option, pages().selectedPlant(), "Plant");
        assertEquals("", pages().quantity(), "Quantity");
    }

    @Then("the Sell Plant page should have a breadcrumb link {string} to {string}")
    public void breadcrumb(String text, String path) {
        assertEquals(text, pages().breadcrumbText());
        assertEquals(path, pages().breadcrumbPath());
    }

    @Then("the Plant dropdown should offer {string} but not {string}")
    public void dropdownOffers(String offered, String notOffered) {
        List<String> names = offeredNames();
        assertTrue(names.contains(sales.nameOf(offered)), offered + " is missing in " + names);
        assertTrue(!names.contains(sales.nameOf(notOffered)), notOffered + " is offered in " + names);
    }

    @Then("the Plant dropdown should list only plants in stock, sorted by name")
    public void dropdownSorted() {
        for (String option : pages().plantOptions()) {
            assertTrue(option.matches(".+ \\(Stock: [1-9][\\d,]*\\)"), "not in stock or wrong format: " + option);
        }
        List<String> names = offeredNames();
        assertEquals(names.stream().sorted(String.CASE_INSENSITIVE_ORDER).toList(), names, "order of the plants");
    }

    @Then("the Plant dropdown should show the stock of {string} as {string}")
    public void dropdownStock(String plant, String stock) {
        String name = sales.nameOf(plant);
        String option = pages().plantOptions().stream().filter(o -> o.startsWith(name)).findFirst().orElse("");
        assertEquals(name + " " + stock, option);
    }

    @Then("the Plant dropdown should offer no plant")
    public void dropdownEmpty() {
        assertEquals(List.of(), pages().plantOptions());
    }

    @Then("the sale summary should read {string}")
    public void saleSummary(String summary) {
        assertEquals(summary, pages().saleSummary());
    }

    private List<String> offeredNames() {
        return pages().plantOptions().stream().map(option -> option.replaceFirst(" \\(Stock: .*", "")).toList();
    }

    // ---------- Sales list page ----------

    @When("I open the sales list of the plant for sale")
    public void openSales() {
        pages().openSalesOf(sales.plant.name());
    }

    @When("I open the sales list of the plant for sale with the page size {string} in the address")
    public void openSalesWithSize(String size) {
        pages().openSalesOf(sales.plant.name(), size);
    }

    @When("I search the sales list for the first word of {string} in upper case")
    public void searchUpperCase(String plant) {
        pages().openSalesList();
        pages().search(sales.nameOf(plant).split(" ")[0].toUpperCase());
    }

    // the plants of one scenario share a number in their names, so searching for it lists only their sales
    @When("I choose the customer type {string} in the sales list of these plants")
    public void chooseCustomerType(String type) {
        String number = sales.plants.values().iterator().next().name().replaceAll("\\D", "");
        pages().openSalesOf(number);
        assertEquals(sales.plants.size(), pages().rowCount(), "sales before the filter is used");
        pages().chooseCustomerType(type);
    }

    @When("I filter the sales list of the plant for sale from {string} to {string}")
    public void filterByDate(String from, String to) {
        pages().openSalesOf(sales.plant.name());
        pages().saleRow(sales.plant.name());   // the sale is listed before the filter is used
        pages().filterBySoldDate(from, to);
    }

    @When("I filter the sales list of the plant for sale by the day before that sale")
    public void filterByDayBefore() {
        String day = sales.soldDay().minusDays(1).toString();
        filterByDate(day, day);
    }

    @When("I filter the sales list by the Sri Lanka date of that sale")
    public void filterBySoldDay() {
        String day = sales.soldDay().toString();
        pages().filterBySoldDate(day, day);
    }

    @When("I choose to delete the sale of the plant for sale in the sales list")
    public void chooseDelete() {
        pages().openSalesOf(sales.plant.name());
        pages().chooseDelete(sales.plant.name());
    }

    @When("I confirm deleting the sale")
    public void confirmDelete() {
        pages().confirmDelete();
    }

    @Then("I should be on the Sales list page")
    public void onSalesList() {
        assertEquals("/admin/sales", pages().currentPath());
    }

    // {plant} in the expected text stands for the unique name of the plant
    @Then("the delete sale dialog should ask {string}")
    public void dialogAsks(String question) {
        assertEquals(question.replace("{plant}", sales.plant.name()), pages().deleteDialogMessage());
    }

    @Then("the delete sale dialog should have the buttons {string} and {string}")
    public void dialogButtons(String first, String second) {
        assertEquals(List.of(first, second), pages().deleteDialogButtons());
    }

    @Then("the sales list should show the plant for sale with quantity {string}, total price {string} and customer {string}")
    public void salesListShows(String quantity, String totalPrice, String customer) {
        assertEquals(new SalesPages.SaleRow(quantity, totalPrice, customer), pages().saleRow(sales.plant.name()));
    }

    @Then("the sales list should show only {string}, not {string}, with quantity {string} and customer {string}")
    public void salesListShowsOnly(String plant, String hidden, String quantity, String customer) {
        pages().waitUntilNotListed(sales.nameOf(hidden));
        assertEquals(List.of(sales.nameOf(plant)), pages().listedPlants());
        SalesPages.SaleRow row = pages().saleRow(sales.nameOf(plant));
        assertEquals(quantity, row.quantity(), "quantity");
        assertEquals(customer, row.customer(), "customer");
    }

    @Then("the sales list should show that sale with its sold date in Sri Lanka time")
    public void soldDateShown() {
        assertEquals(PAGE_DATE.format(sales.soldAt), pages().soldDate(sales.plant.name()));
    }

    @Then("the sales list should be empty with the message {string}")
    public void salesListIsEmpty(String message) {
        assertEquals(message, pages().emptyListMessage());
    }

    @Then("the sales list should show {int} sales")
    public void rowCount(int count) {
        assertEquals(count, pages().rowCount());
    }

    @Then("the sales list summary should read {string}")
    public void listSummary(String summary) {
        assertEquals(summary, pages().listSummary());
    }

    @Then("the sales list should show no error")
    public void noError() {
        assertEquals("", pages().alertText(), "message on the page");
    }

    // ---------- both sales pages ----------

    @Then("the sales page should show the error {string} below the {string} field")
    public void errorBelow(String message, String label) {
        assertEquals(message, pages().errorBelow(label));
    }

    // ---------- Dashboard page ----------

    @When("I open the dashboard")
    public void openDashboard() {
        pages().openDashboard();
    }

    @When("I follow the View {word} link on the dashboard")
    public void followDashboardLink(String card) {
        pages().followDashboardLink(card);
    }

    @Then("the top bar should show the name {string}")
    public void appName(String name) {
        assertEquals(name, pages().appName());
    }

    @Then("the Sales card should show {int} more sales and {string} more revenue")
    public void salesCard(int moreSales, String moreRevenue) {
        JsonPath before = sales.dashboardBefore;
        int total = before.getInt("data.sales.total") + moreSales;
        BigDecimal revenue = new BigDecimal(before.getString("data.sales.revenue"))
                .add(new BigDecimal(moreRevenue.replace(",", "")));
        assertEquals(String.format(Locale.US, "%,d", total), pages().dashboardValue("total-sales"), "Total sales");
        assertEquals(String.format(Locale.US, "%,.2f", revenue), pages().dashboardValue("total-revenue"), "Total revenue");
    }

    @Then("the Client Users card should count the accounts of the users list, without the Admin")
    public void clientUsersCard() {
        List<String> found = SalesApi.listUsers(ctx.token, Map.of("search", Config.ADMIN_USER, "size", 100))
                .then().statusCode(200).extract().path("data.content.username");
        assertTrue(!found.contains(Config.ADMIN_USER), "the users list contains the Admin account");
        assertEquals(usersWithStatus("ALL"), pages().dashboardValue("total-users"), "Total");
        assertEquals(usersWithStatus("ACTIVE"), pages().dashboardValue("active-users"), "Active");
        assertEquals(usersWithStatus("INACTIVE"), pages().dashboardValue("inactive-users"), "Inactive");
    }

    @Then("the dashboard link should open {string} with the heading {string}")
    public void linkOpens(String path, String heading) {
        String title = pages().pageTitle();   // waits until the page is shown
        assertEquals(path, pages().currentPath(), "page opened by the link");
        assertEquals(heading, title, "heading");
    }

    private String usersWithStatus(String status) {
        int count = SalesApi.listUsers(ctx.token, Map.of("status", status, "size", 1))
                .then().statusCode(200).extract().path("data.totalElements");
        return String.format(Locale.US, "%,d", count);
    }
}
