package qa.automation.plant;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import qa.automation.common.TestContext;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Map;

import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PlantApiSteps {
    private static final String ORIGINAL_PRICE = "12.5";
    private static final String ORIGINAL_QUANTITY = "10";

    private final TestContext context;
    private final PlantTestData data;
    private String plantName;
    private int plantId;
    private int missingPlantId;
    private String expectedPrice;
    private int expectedQuantity;
    private long requestedQuantity;

    public PlantApiSteps(TestContext context, PlantTestData data) {
        this.context = context;
        this.data = data;
    }

    @Given("a plant with a unique name exists")
    public void plantExists() {
        plantName = PlantTestData.uniqueName("PMPlant");
        plantId = data.createExistingPlant(plantName, ORIGINAL_PRICE, ORIGINAL_QUANTITY);
    }

    @When("I create a plant named {string} with price {string} and quantity {string}")
    public void createNamed(String name, String price, String quantity) {
        plantName = name;
        expectedPrice = price;
        expectedQuantity = Integer.parseInt(quantity);
        context.response = data.createPlant(data.subcategory(), name, price, quantity);
    }

    @When("I create a plant with a unique name, price {string} and quantity {string}")
    public void createUnique(String price, String quantity) {
        createNamed(PlantTestData.uniqueName("PMPlant"), price, quantity);
    }

    @Then("the saved plant should match the submitted details")
    public void savedPlantMatches() {
        plantId = context.response.jsonPath().getInt("data.id");
        assertTrue(plantId > 0, "Expected a positive plant ID in the creation response");
        assertStoredPlant(expectedPrice, expectedQuantity);
    }

    @When("I create another plant with the same name in upper case")
    public void createDuplicate() {
        context.response = data.createPlant(data.subcategory(),
                plantName.toUpperCase(Locale.ROOT), ORIGINAL_PRICE, ORIGINAL_QUANTITY);
    }

    @Then("the original plant should be unchanged")
    public void originalPlantIsUnchanged() {
        assertStoredPlant(ORIGINAL_PRICE, Integer.parseInt(ORIGINAL_QUANTITY));
    }

    @When("I create a plant in a main category")
    public void createInMainCategory() {
        context.response = data.createPlant(data.createMainCategory(),
                PlantTestData.uniqueName("PMPlant"), ORIGINAL_PRICE, ORIGINAL_QUANTITY);
    }

    @When("I change the price of that plant to {string} keeping the same name")
    public void changePrice(String price) {
        expectedPrice = price;
        context.response = PlantApi.update(data.token(), plantId, data.subcategory().id(),
                plantName, price, ORIGINAL_QUANTITY);
    }

    @Then("the saved price should change while the other plant details stay the same")
    public void savedPriceHasChanged() {
        assertStoredPlant(expectedPrice, Integer.parseInt(ORIGINAL_QUANTITY));
    }

    @When("I update that plant with quantity {string}")
    public void updateQuantity(String quantity) {
        requestedQuantity = Long.parseLong(quantity);
        context.response = PlantApi.update(data.token(), plantId, data.subcategory().id(),
                plantName, ORIGINAL_PRICE, quantity);
    }

    @Then("the quantity should be saved exactly or rejected with a quantity field error")
    public void checkUpdatedQuantity() {
        int status = context.response.statusCode();
        assertTrue(status == 200 || status == 400,
                () -> "Expected HTTP 200 or 400 for the quantity update, received HTTP "
                        + status + ". Response: " + context.response.asString());
        if (status == 200) {
            Response saved = PlantApi.get(data.token(), plantId);
            saved.then().statusCode(200);
            assertEquals(requestedQuantity, saved.jsonPath().getLong("data.quantity"), "Saved quantity");
            return;
        }
        String fieldError = context.response.jsonPath().getString("errors.quantity");
        assertTrue(fieldError != null && !fieldError.isBlank(),
                () -> "HTTP 400 must explain the error for the quantity field. Response: "
                        + context.response.asString());
        assertStoredPlant(ORIGINAL_PRICE, Integer.parseInt(ORIGINAL_QUANTITY));
    }

    private void assertStoredPlant(String price, int quantity) {
        Response stored = PlantApi.get(data.token(), plantId);
        stored.then().statusCode(200);
        Map<String, Object> plant = stored.jsonPath().getMap("data");
        assertNotNull(plant, "Expected plant details in the response");
        assertEquals(plantId, stored.jsonPath().getInt("data.id"), "Plant ID");
        assertEquals(plantName, plant.get("name"), "Plant name");
        assertEquals(Integer.valueOf(data.subcategory().id()), PlantApi.categoryId(plant), "Subcategory ID");
        assertEquals(quantity, stored.jsonPath().getInt("data.quantity"), "Quantity");
        assertNotNull(plant.get("price"), "Expected a saved price");
        BigDecimal actualPrice = new BigDecimal(plant.get("price").toString());
        assertEquals(0, new BigDecimal(price).compareTo(actualPrice),
                () -> "Expected price " + price + " but found " + actualPrice);
    }

    @Given("a test plant has been deleted")
    public void deleteTemporaryPlant() {
        missingPlantId = data.createExistingPlant(PlantTestData.uniqueName("PMPlant"),
                ORIGINAL_PRICE, ORIGINAL_QUANTITY);
        data.deleteExistingPlant(missingPlantId);
    }

    @When("I request that deleted plant")
    public void requestDeletedPlant() {
        context.response = PlantApi.get(data.token(), missingPlantId);
    }

    @When("I list plants with page size {int}")
    public void listPlants(int size) {
        context.response = PlantApi.list(data.token(), size);
    }

    @Given("an owned plant fixture exists")
    public void createFixture() {
        plantExists();
    }

    @Given("the owned plant fixture has a recorded sale")
    public void recordSale() {
        data.sellExistingPlant(plantId);
    }

    @When("I submit the following plant JSON")
    public void createFromJson(String json) {
        String payload = json.replace("{fixtureName}", PlantTestData.uniqueName("PMPlant"));
        if (payload.contains("{subCategoryId}")) {
            payload = payload.replace("{subCategoryId}", Integer.toString(data.subcategory().id()));
        }
        context.response = data.createPlantJson(payload);
    }

    @When("I create a valid plant with a name of exactly {int} characters")
    public void createWithNameLength(int count) {
        String unique = PlantTestData.uniqueName("PM");
        plantName = unique + "a".repeat(count - unique.length());
        context.response = data.createPlant(data.subcategory(), plantName, ORIGINAL_PRICE, ORIGINAL_QUANTITY);
    }

    @Then("the created plant should have the exact fixture name in storage")
    public void exactName() {
        int id = context.response.jsonPath().getInt("data.id");
        PlantApi.get(data.token(), id).then().statusCode(200).body("data.name", equalTo(plantName));
    }

    @Then("the created plant should have stored price {string} and quantity {int}")
    public void verifyCreatedDetails(String price, int quantity) {
        int id = context.response.jsonPath().getInt("data.id");
        Response saved = readPlant(id);
        assertMoney(price, saved.jsonPath().get("data.price"), "Saved price");
        assertEquals(quantity, saved.jsonPath().getInt("data.quantity"), "Saved quantity");
    }

    @When("I update only the quantity of the owned plant to {int}")
    public void updateQuantity(int quantity) {
        context.response = PlantApi.update(data.token(), plantId, data.subcategory().id(),
                plantName, ORIGINAL_PRICE, Integer.toString(quantity));
    }

    @Then("the owned plant should still have its original name and quantity {int}")
    public void verifyNameAndQuantity(int quantity) {
        Response saved = readPlant(plantId);
        assertEquals(plantName, saved.jsonPath().getString("data.name"), "Saved name");
        assertEquals(quantity, saved.jsonPath().getInt("data.quantity"), "Saved quantity");
    }

    @When("I request deletion of the owned plant")
    public void deleteOwnedPlant() {
        context.response = PlantApi.deletePlant(data.token(), plantId);
    }

    @Then("the owned plant should still be retrievable")
    public void verifyPlantStillExists() {
        PlantApi.get(data.token(), plantId).then().statusCode(200).body("data.name", equalTo(plantName));
    }

    @When("I rename the owned plant to the name of another fixture")
    public void renameToExistingName() {
        String otherName = PlantTestData.uniqueName("PMOther");
        data.createExistingPlant(otherName, ORIGINAL_PRICE, ORIGINAL_QUANTITY);
        context.response = PlantApi.update(data.token(), plantId, data.subcategory().id(), otherName, ORIGINAL_PRICE, ORIGINAL_QUANTITY);
    }

    @Then("the plant response success flag should be {word}")
    public void responseSuccessFlag(String value) {
        assertTrue(value.equals("true") || value.equals("false"), "Expected true or false in the scenario");
        context.response.then().body("success", equalTo(Boolean.parseBoolean(value)));
    }

    private Response readPlant(int id) {
        return PlantApi.get(data.token(), id).then().log().ifValidationFails().statusCode(200).extract().response();
    }

    private static void assertMoney(String expected, Object value, String label) {
        assertNotNull(value, label);
        assertEquals(0, new BigDecimal(expected).compareTo(new BigDecimal(value.toString())),
                () -> label + " should equal " + expected + " but was " + value);
    }
}