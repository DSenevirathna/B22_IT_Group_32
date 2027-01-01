package qa.automation.sales;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import qa.automation.common.TestContext;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class SalesUiSteps {
    private final TestContext ctx;

    public SalesUiSteps(TestContext ctx) { this.ctx = ctx; }

    private SalesPages pages() { return new SalesPages(ctx.driver); }

    // ---------- Sell Plant page ----------

    @When("I sell {int} unit(s) of the plant for sale on the Sell Plant page")
    public void sellOnPage(int quantity) {
        pages().sellPlant(ctx.itemName, quantity);
    }

    @When("I sell {int} unit(s) on the Sell Plant page without selecting a plant")
    public void sellWithoutPlant(int quantity) {
        pages().sellWithoutPlant(quantity);
    }

    @Then("I should still be on the Sell Plant page")
    public void stillOnSellPage() {
        assertEquals("/admin/sales/new", pages().currentPath());
    }

    // ---------- Sales list page ----------

    @When("I filter the sales list of the plant for sale from {string} to {string}")
    public void filterByDate(String from, String to) {
        pages().openSalesOf(ctx.itemName);
        pages().saleRow(ctx.itemName);   // the sale is listed before the filter is used
        pages().filterBySoldDate(from, to);
    }

    @When("I choose to delete the sale of the plant for sale in the sales list")
    public void chooseDelete() {
        pages().openSalesOf(ctx.itemName);
        pages().chooseDelete(ctx.itemName);
    }

    @When("I confirm deleting the sale")
    public void confirmDelete() {
        pages().confirmDelete();
    }

    // {plant} in the expected text stands for the unique name of the plant
    @Then("the delete sale dialog should ask {string}")
    public void dialogAsks(String question) {
        assertEquals(question.replace("{plant}", ctx.itemName), pages().deleteDialogMessage());
    }

    @Then("the sales list should show the plant for sale with quantity {string}, total price {string} and customer {string}")
    public void salesListShows(String quantity, String totalPrice, String customer) {
        assertEquals(new SalesPages.SaleRow(quantity, totalPrice, customer), pages().saleRow(ctx.itemName));
    }

    @Then("the sales list of the plant for sale should show {string}")
    public void salesListIsEmpty(String message) {
        pages().openSalesOf(ctx.itemName);
        assertEquals(message, pages().emptyListMessage());
    }

    // ---------- both sales pages ----------

    @Then("the sales page should show the error {string} below the {string} field")
    public void errorBelow(String message, String label) {
        assertEquals(message, pages().errorBelow(label));
    }

    // ---------- Dashboard page ----------

    @When("I follow the View users link on the dashboard")
    public void followViewUsers() {
        pages().openUsersFromDashboard();
    }

    @Then("the dashboard link should open {string} with the heading {string}")
    public void linkOpens(String path, String heading) {
        String title = pages().pageTitle();   // waits until the page is shown
        assertEquals(path, pages().currentPath(), "page opened by the link");
        assertEquals(heading, title, "heading");
    }
}
