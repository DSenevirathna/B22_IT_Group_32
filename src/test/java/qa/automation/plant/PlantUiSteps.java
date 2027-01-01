package qa.automation.plant;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.WebElement;
import qa.automation.common.TestContext;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PlantUiSteps {
    private final TestContext context;
    private final PlantTestData data;
    private String plantName;
    private int expectedQuantity;
    private BigDecimal expectedPrice;

    public PlantUiSteps(TestContext context, PlantTestData data) {
        this.context = context;
        this.data = data;
    }

    private PlantUiPage page() {
        return new PlantUiPage(context.driver);
    }

    @When("I add a plant with a unique name, price {string} and quantity {string}")
    public void addUnique(String price, String quantity) {
        expectedPrice = new BigDecimal(price);
        expectedQuantity = Integer.parseInt(quantity);
        addNamed(PlantTestData.uniqueName("PMPlant"), price, quantity);
    }

    @When("I add a plant named {string} with price {string} and quantity {string}")
    public void addNamed(String name, String price, String quantity) {
        plantName = name;
        PlantTestData.Category category = data.subcategory();
        data.trackUiSubmission(name);
        page().addPlant(name, category, price, quantity);
    }

    @Then("the plant creation confirmation should be shown")
    public void showsCreationConfirmation() {
        page().waitForCreationMessage();
    }

    @Then("the plants list should show the new plant with its submitted details")
    public void listShowsPlant() {
        PlantUiPage plants = page();
        plants.search(plantName);
        WebElement row = plants.findRowByName(plantName);
        assertEquals(expectedQuantity, plants.quantity(row), "Displayed quantity");
        assertEquals(0, expectedPrice.compareTo(plants.price(row)), "Displayed price");
        assertTrue(plants.category(row).contains(data.subcategory().name()),
                () -> "Expected the row to show subcategory " + data.subcategory().name());
    }

    @Then("the plant form should show {string} for {string}")
    public void showsFieldError(String message, String field) {
        page().waitForFieldError(field, message);
    }

    @Given("a plant with quantity {string} exists in the system")
    public void plantExists(String quantity) {
        plantName = PlantTestData.uniqueName("PMPlant");
        expectedQuantity = Integer.parseInt(quantity);
        data.createExistingPlant(plantName, "5", quantity);
    }

    @When("I search the plants list for an unused plant name")
    public void searchForMissingPlant() {
        page().search(PlantTestData.uniqueName("PMMissing"));
    }

    @Then("the plants list should show no matching results")
    public void showsNoResults() {
        page().waitForEmptyResults();
    }

    @Then("the new plant should show the Low badge")
    public void showsLow() {
        checkLowBadge(true);
    }

    @Then("the new plant should not show the Low badge")
    public void noLow() {
        checkLowBadge(false);
    }

    private void checkLowBadge(boolean expectedBadge) {
        PlantUiPage plants = page();
        plants.search(plantName);
        WebElement row = plants.findRowByName(plantName);
        assertEquals(expectedQuantity, plants.quantity(row), "Displayed quantity");
        assertEquals(expectedBadge, plants.hasLowBadge(row),
                () -> "Low badge visibility for quantity " + expectedQuantity);
    }
}
