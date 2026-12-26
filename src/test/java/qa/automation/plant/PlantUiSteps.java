package qa.automation.plant;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import qa.automation.common.CommonApi;
import qa.automation.common.TestContext;
import qa.automation.common.TestData;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PlantUiSteps {
    private final TestContext ctx;
    private int subCategoryId;

    public PlantUiSteps(TestContext ctx) { this.ctx = ctx; }

    private PlantUiPage pages() { return new PlantUiPage(ctx.driver); }

    @Given("a sub-category exists for the plant UI tests")
    public void subCategory() {
        subCategoryId = TestData.createSubCategory(CommonApi.adminToken());
    }

    @When("I add a plant with a unique name, price {string} and quantity {string}")
    public void addUnique(String price, String qty) {
        ctx.itemName = TestData.unique("Auto");
        pages().addPlant(ctx.itemName, price, qty);
    }

    @When("I add a plant named {string} with price {string} and quantity {string}")
    public void addNamed(String name, String price, String qty) {
        pages().addPlant(name, price, qty);
    }

    @Then("the plants list should show the new plant")
    public void listShowsPlant() {
        pages().search(ctx.itemName);
        assertTrue(pages().rowText(ctx.itemName).contains(ctx.itemName));
    }

    @Given("a plant with quantity {string} exists in the system")
    public void plantExists(String qty) {
        ctx.itemName = TestData.unique("Auto");
        PlantApi.create(CommonApi.adminToken(), subCategoryId, ctx.itemName, "5", qty)
                .then().statusCode(201);
    }

    @When("I search the plants list for {string}")
    public void search(String text) {
        pages().search(text);
    }

    @Then("the new plant should show the Low badge")
    public void showsLow() {
        pages().search(ctx.itemName);
        assertTrue(pages().rowText(ctx.itemName).contains("Low"), "Low badge missing");
    }

    @Then("the new plant should not show the Low badge")
    public void noLow() {
        pages().search(ctx.itemName);
        assertFalse(pages().rowText(ctx.itemName).contains("Low"), "Low badge shown");
    }
}