package qa.automation.plant;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import qa.automation.common.TestContext;
import qa.automation.common.TestData;

public class PlantApiSteps {
    private final TestContext ctx;
    private int subCategoryId;
    private int plantId;

    public PlantApiSteps(TestContext ctx) { this.ctx = ctx; }

    @Given("a sub-category exists for my plants")
    public void subCategory() { subCategoryId = TestData.createSubCategory(ctx.token); }

    @Given("a plant with a unique name exists")
    public void plantExists() {
        ctx.itemName = TestData.unique("Auto");
        ctx.response = PlantApi.create(ctx.token, subCategoryId, ctx.itemName, "12.5", "10");
        ctx.response.then().statusCode(201);
        plantId = ctx.response.jsonPath().getInt("data.id");
    }

    @When("I create a plant named {string} with price {string} and quantity {string}")
    public void createNamed(String name, String price, String qty) {
        ctx.response = PlantApi.create(ctx.token, subCategoryId, name, price, qty);
    }

    @When("I create a plant with a unique name, price {string} and quantity {string}")
    public void createUnique(String price, String qty) {
        ctx.itemName = TestData.unique("Auto");
        ctx.response = PlantApi.create(ctx.token, subCategoryId, ctx.itemName, price, qty);
    }

    @When("I create another plant with the same name in upper case")
    public void createDuplicate() {
        ctx.response = PlantApi.create(ctx.token, subCategoryId, ctx.itemName.toUpperCase(), "12.5", "10");
    }

    @When("I create a plant in a main category")
    public void createInMainCategory() {
        int mainId = TestData.createMainCategory(ctx.token);
        ctx.response = PlantApi.create(ctx.token, mainId, TestData.unique("Auto"), "12.5", "10");
    }

    @When("I change the price of that plant to {string} keeping the same name")
    public void changePrice(String price) {
        ctx.response = PlantApi.update(ctx.token, plantId, subCategoryId, ctx.itemName, price, "10");
    }

    @When("I request the plant with id {int}")
    public void getPlant(int id) { ctx.response = PlantApi.get(ctx.token, id); }

    @When("I list plants with page size {int}")
    public void listPlants(int size) { ctx.response = PlantApi.list(ctx.token, size); }
}