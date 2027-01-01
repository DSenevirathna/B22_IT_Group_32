package qa.automation.plant;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import org.openqa.selenium.TimeoutException;
import qa.automation.common.TestContext;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PlantUiSteps {
    private final TestContext context;
    private final PlantTestData data;
    private String plantName;
    private int expectedQuantity;
    private BigDecimal expectedPrice;
    private String paginationSearch;
    private final Set<String> paginationPlants = new LinkedHashSet<>();
    private String remainingPlant;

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
        PlantUiPage.PlantDetails row = plants.plantDetails(plantName);
        assertEquals(expectedQuantity, row.quantity(), "Displayed quantity");
        assertEquals(0, expectedPrice.compareTo(row.price()), "Displayed price");
        assertTrue(row.category().contains(data.subcategory().name()),
                () -> "Expected the row to show subcategory " + data.subcategory().name());
    }

    @Then("the plant form should show {string} for {string}")
    public void showsFieldError(String message, String field) {
        try {
            page().waitForFieldError(field, message);
        } catch (TimeoutException validationMissing) {
            Response saved;
            try {
                saved = data.savedUiPlant();
            } catch (RuntimeException | AssertionError lookupFailure) {
                validationMissing.addSuppressed(lookupFailure);
                throw validationMissing;
            }
            if (saved != null) {
                String detail = "The app saved plant '" + plantName + "' with price "
                        + saved.jsonPath().getString("data.price") + " and quantity "
                        + saved.jsonPath().getString("data.quantity")
                        + ". Expected validation for " + field + ": " + message;
                throw new AssertionError(detail, validationMissing);
            }
            throw validationMissing;
        }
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

    @Given("eleven plants share a unique name prefix")
    public void preparePaginatedPlants() {
        paginationSearch = PlantTestData.uniqueName("PMPaging");
        for (int number = 1; number <= 11; number++) {
            String name = paginationSearch + " " + number;
            data.createExistingPlant(name, "5", "10");
            paginationPlants.add(name);
        }
    }

    @When("I search the plant list for those eleven plants")
    public void searchPaginatedPlants() {
        page().search(paginationSearch);
    }

    @Then("the first page should show ten matching plants out of eleven")
    public void firstPageShowsTenPlants() {
        PlantUiPage.PlantListPage firstPage = page().readListPage(1, paginationPlants);
        assertAll("First page of the eleven matching plants",
                () -> assertEquals(10, firstPage.rowCount(), "Plant rows on page 1"),
                () -> assertEquals(10, Set.copyOf(firstPage.matchingNames()).size(), "Distinct test plants on page 1"),
                () -> assertEquals("Showing 1-10 of 11 plants", normalizeRange(firstPage.summary()), "Page 1 summary"));
        remainingPlant = paginationPlants.stream()
                .filter(name -> !firstPage.matchingNames().contains(name))
                .findFirst().orElseThrow();
    }

    @When("I open the second page of the plant search results")
    public void openSecondPlantPage() {
        page().openSecondPage();
    }

    @Then("the second page should show the remaining plant and its correct summary")
    public void secondPageShowsRemainingPlant() {
        PlantUiPage.PlantListPage secondPage = page().readListPage(11, paginationPlants);
        assertAll("Second page of the eleven matching plants",
                () -> assertEquals(1, secondPage.rowCount(), () -> "Plant rows on page 2. Summary: " + secondPage.summary()),
                () -> assertEquals(List.of(remainingPlant), secondPage.matchingNames(), "Plant on page 2"),
                () -> assertEquals("Showing 11 of 11 plants", secondPage.summary(), "Page 2 summary"));
    }

    private static String normalizeRange(String summary) {
        return summary.replaceAll("\\s*[-–—]\\s*", "-");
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
        PlantUiPage.StockDetails row = plants.stockDetails(plantName);
        assertEquals(expectedQuantity, row.quantity(), "Displayed quantity");
        assertEquals(expectedBadge, row.hasLowBadge(),
                () -> "Low badge visibility for quantity " + expectedQuantity);
    }
}