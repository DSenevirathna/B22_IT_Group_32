package qa.automation.plant;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import qa.automation.common.TestContext;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Map;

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
}
