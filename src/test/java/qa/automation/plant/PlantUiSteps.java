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
import java.util.Locale;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PlantUiSteps {
    private static final String PRICE = "12.50";
    private static final String QUANTITY = "10";

    private final TestContext context;
    private final PlantTestData data;
    private String plantName;
    private int expectedQuantity;
    private BigDecimal expectedPrice;
    private String paginationSearch;
    private final Set<String> paginationPlants = new LinkedHashSet<>();
    private String remainingPlant;
    private int plantId;
    private String missingId;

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

    @Then("the invalid plant submission should not create a record")
    public void checkInvalidSubmissionDidNotSave() {
        assertNull(data.savedUiPlant(), "The invalid form submission created a plant");
    }

    @Given("an owned UI plant fixture exists")
    public void uiFixture() {
        plantName = PlantTestData.uniqueName("PMPlant");
        plantId = data.createExistingPlant(plantName, PRICE, QUANTITY);
    }

    @Given("the owned UI plant fixture has a recorded sale")
    public void sellFixture() {
        data.sellExistingPlant(plantId);
    }

    @Given("an owned UI plant ID no longer exists")
    public void removedFixture() {
        uiFixture();
        data.deleteExistingPlant(plantId);
        missingId = Integer.toString(plantId);
    }

    @When("I edit the owned plant from the admin list")
    public void editFixture() {
        page().openPlantEdit(plantName, plantId);
    }

    @When("I open the edit page for the removed plant ID")
    public void editRemovedFixture() {
        page().openEditPage(missingId);
    }

    @Then("the edit page should report that the plant was not found")
    public void editPageReportsNotFound() {
        PlantUiPage plants = page();
        plants.waitForLabel("Plant not found");
        assertTrue(plants.hasBackToPlants(), "Expected the Back to Plants action");
        assertFalse(plants.hasPlantEditor(), "An unknown plant should not have an editable form");
    }

    @Then("the edit form should show the original price with two decimals")
    public void checkEditFormPrice() {
        PlantUiPage plants = page();
        plants.waitForLabel("Edit Plant");
        assertEquals("12.50", plants.fieldValue("Price"), "Prepopulated edit price");
    }

    @When("I save the edited plant with quantity {string}")
    public void saveQuantity(String quantity) {
        PlantUiPage plants = page();
        plants.changeField("Quantity", quantity);
        plants.saveForm();
    }

    @When("I save the edited plant with price {string}")
    public void savePrice(String price) {
        expectedPrice = new BigDecimal(price);
        PlantUiPage plants = page();
        plants.changeField("Price", price);
        plants.saveForm();
    }

    @Then("the updated quantity {int} should be listed under the original name")
    public void checkUpdatedQuantity(int expected) {
        PlantUiPage plants = page();
        plants.waitForLabel("Plant updated successfully");
        plants.waitForListRoute();
        plants.search(plantName);
        assertEquals(expected, plants.plantDetails(plantName).quantity(), "Displayed quantity");
        assertEquals(plantName, readOwnedPlant().jsonPath().getString("data.name"), "Original name");
    }

    @Then("the edited price should be shown on the plant list")
    public void checkUpdatedPrice() {
        PlantUiPage plants = page();
        plants.waitForLabel("Plant updated successfully");
        plants.waitForListRoute();
        plants.search(plantName);
        assertEquals(0, expectedPrice.compareTo(plants.plantDetails(plantName).price()), "Listed price");
    }

    @When("I open the new plant form with a subcategory fixture available")
    public void openAddWithCategory() {
        data.subcategory();
        page().openAddForm();
    }

    @Then("the category dropdown should group the subcategory under its nonselectable parent")
    public void checkCategoryChoices() {
        PlantUiPage plants = page();
        assertEquals("Select a category", plants.categoryPlaceholder());
        assertEquals(data.parentCategory().name(), plants.parentGroupFor(data.subcategory()));
        assertTrue(plants.canSelectCategory(data.subcategory().id()), "Subcategory should be selectable");
        assertFalse(plants.canSelectCategory(data.parentCategory().id()), "Parent must not be selectable");
    }

    @When("I try to add the fixture name in a different case on the admin form")
    public void tryUiDuplicate() {
        String updatedName = plantName.toUpperCase(Locale.ROOT);
        data.trackUiSubmission(updatedName);
        page().addPlant(updatedName, data.subcategory(), PRICE, QUANTITY);
    }

    @When("I open the delete confirmation for the owned plant")
    public void openDeleteConfirmation() {
        page().chooseDelete(plantName);
    }

    @Then("the plant delete dialog should name the plant and offer Cancel and Delete")
    public void checkDeleteConfirmation() {
        PlantUiPage plants = page();
        String message = plants.deleteDialogMessage();
        assertTrue(message.contains("Are you sure you want to delete the plant"), message);
        assertTrue(message.contains(plantName), "Expected the dialog to name the plant");
        assertTrue(plants.hasDeleteDialogAction("Cancel"), "Cancel button");
        assertTrue(plants.hasDeleteDialogAction("Delete"), "Delete button");
    }

    @When("I choose {string} in the plant delete dialog")
    public void chooseDeleteAction(String action) {
        page().chooseDeleteDialogAction(action);
    }

    @Then("the plant should be deleted and absent from the admin list")
    public void plantDeleted() {
        PlantUiPage plants = page();
        plants.waitForLabel("Plant deleted successfully");
        plants.search(plantName);
        plants.waitForEmptyResults();
        PlantApi.get(data.token(), plantId).then().statusCode(404);
    }

    @Then("the app should refuse deletion because of sales and keep the plant")
    public void soldPlantRemains() {
        page().waitForLabel("Plant cannot be deleted because it has sales records.");
        plantRemains();
    }

    @Then("the owned plant should remain in the admin list")
    public void plantRemains() {
        PlantUiPage plants = page();
        plants.search(plantName);
        plants.waitForPlantRow(plantName);
        assertEquals(plantName, readOwnedPlant().jsonPath().getString("data.name"));
    }

    @When("I submit a new plant form with a price of {string} and quantity {string}")
    public void submitNewPlant(String price, String quantity) {
        plantName = PlantTestData.uniqueName("PMPlant");
        submitOwnedName(plantName, price, quantity);
    }

    private void submitOwnedName(String inputName, String price, String quantity) {
        data.trackUiSubmission(inputName);
        page().addPlant(inputName, data.subcategory(), price, quantity);
    }

    @Then("the created plant should have zero quantity and a Low badge")
    public void checkCreatedZeroStock() {
        page().waitForCreationMessage();
        checkAdminBadge(plantName, 0);
    }

    private void checkAdminBadge(String plantName, int quantity) {
        PlantUiPage plants = page();
        plants.search(plantName);
        PlantUiPage.StockDetails stock = plants.stockDetails(plantName);
        assertEquals(quantity, stock.quantity(), "Displayed quantity");
        assertTrue(stock.hasLowBadge(), "Expected a Low badge for quantity " + quantity);
    }

    private Response readOwnedPlant() {
        Response response = PlantApi.get(data.token(), plantId);
        response.then().statusCode(200);
        return response;
    }
}