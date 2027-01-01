package qa.automation.category;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import qa.automation.common.TestContext;
import qa.automation.common.TestData;
import java.util.List;
import java.util.Map;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class CategoryApiSteps {
    private final TestContext ctx;
    private final CategoryTestData data;
    private int mainId;
    private int usedId;

    public CategoryApiSteps(TestContext ctx, CategoryTestData data) {
        this.ctx = ctx;
        this.data = data;
    }

    private void create(String name, Integer parentId) {
        ctx.response = CategoryApi.create(ctx.token, name, parentId);
        data.track(ctx.response);
    }

    private void createSub(String name) { create(name, mainId); }

    private void list(Map<String, ?> params) { ctx.response = CategoryApi.list(ctx.token, params); }

    @Given("a main category exists for my categories")
    public void mainExists() { mainId = data.createCategory(data.uniqueName(), null); }

    @When("I create a sub-category whose name is three normal spaces")
    public void createNormalSpaces() { createSub("   "); }

    // The name goes into the JSON body as the escape \u00a0, exactly as written in BUG-CM-05
    @When("I create a sub-category whose name is three non-breaking spaces")
    public void createNonBreakingSpaces() { createSub("\\u00a0".repeat(3)); }

    @When("I list categories with page {int} and size {int}")
    public void listPage(int page, int size) { ctx.response = CategoryApi.listPage(ctx.token, page, size); }

    @Then("the category list in the response should be empty")
    public void listEmpty() { ctx.response.then().body("data.content", empty()); }

    // ---- list, search, filter and sort ----

    @When("I list categories without any parameters")
    public void listDefault() { list(Map.of()); }

    @When("I search categories by part of their name in lower case")
    public void searchPart() { list(Map.of("search", data.base().toLowerCase())); }

    @When("I search categories for {string}")
    public void search(String text) { list(Map.of("search", text)); }

    @When("I list the categories whose parent is {word}")
    public void listByParent(String letter) { list(Map.of("parentId", data.id(letter))); }

    @When("I list my categories sorted by {word} {word}")
    public void listSorted(String sortBy, String sortDir) {
        list(Map.of("search", data.base(), "sortBy", sortBy, "sortDir", sortDir));
    }

    @Then("the response should list the categories {string} in this order")
    public void listed(String letters) { ctx.response.then().body("data.content.name", equalTo(data.names(letters))); }

    @Then("the response should be page {int} with {int} categories in ascending ID order")
    public void defaultPage(int page, int size) {
        ctx.response.then().body("data.page", equalTo(page)).body("data.size", equalTo(size))
                .body("data.content", hasSize(size));
        List<Integer> ids = ctx.response.jsonPath().getList("data.content.id", Integer.class);
        assertEquals(ids.stream().sorted().toList(), ids, "The categories are not sorted by ID ascending");
    }

    @Then("the pagination should show page {int} of size {int} with {int} elements and {int} pages")
    public void pagination(int page, int size, int elements, int pages) {
        ctx.response.then().body("data.page", equalTo(page)).body("data.size", equalTo(size))
                .body("data.totalElements", equalTo(elements)).body("data.totalPages", equalTo(pages));
    }

    // ---- main and sub-category lists ----

    @When("I request all main categories")
    public void mainCategories() { ctx.response = CategoryApi.mainCategories(ctx.token); }

    @When("I request all sub-categories")
    public void subCategories() { ctx.response = CategoryApi.subCategories(ctx.token); }

    @Then("only main categories should be returned, including {word} but not {word}")
    public void onlyMains(String included, String excluded) {
        ctx.response.then().body("data.parentId", everyItem(nullValue()));
        checkNames(included, excluded);
    }

    @Then("only sub-categories should be returned, including {word} but not {word}")
    public void onlySubs(String included, String excluded) {
        ctx.response.then().body("data.parentId", everyItem(notNullValue()));
        checkNames(included, excluded);
    }

    private void checkNames(String included, String excluded) {
        ctx.response.then().body("data.name", hasItem(data.name(included)))
                .body("data.name", not(hasItem(data.name(excluded))));
    }

    // ---- create ----

    @When("I create a main category named {string}")
    public void createMain(String name) { create(name, null); }

    @When("I create a category with the name of {word} in lower case under the parent {word}")
    public void createDuplicate(String letter, String parent) {
        create(data.name(letter).toLowerCase(), data.id(parent));
    }

    @When("I create a category under the parent {word}")
    public void createUnder(String parent) { create(data.name("X"), data.id(parent)); }

    @When("I create a category under the unknown parent ID {int}")
    public void createUnderUnknown(int parentId) { create(data.name("X"), parentId); }

    @When("I create a main category with a space before and after its name")
    public void createWithSpaces() { create(" " + data.base() + " ", null); }

    @Then("the category should be saved without the spaces")
    public void savedTrimmed() {
        ctx.response.then().body("data.name", equalTo(data.base()));
        CategoryApi.get(ctx.token, ctx.response.jsonPath().getInt("data.id"))
                .then().statusCode(200).body("data.name", equalTo(data.base()));
    }

    // ---- get and delete ----

    @When("I request the category with the ID {int}")
    public void getById(int id) { ctx.response = CategoryApi.get(ctx.token, id); }

    @Given("my main category has {int} sub-categories")
    public void hasSubs(int count) {
        usedId = mainId;
        for (int i = 1; i <= count; i++) data.createCategory(data.name(String.valueOf(i)), mainId);
    }

    @Given("a sub-category of my main category has {int} plants")
    public void hasPlants(int count) {
        usedId = data.createCategory(data.name("S"), mainId);
        String plant = TestData.unique("Auto");
        for (int i = 1; i <= count; i++) data.createPlant(usedId, plant + "x" + i);
    }

    @When("I delete the category that is in use")
    public void deleteUsed() { ctx.response = CategoryApi.delete(ctx.token, usedId); }

    @Then("the category that is in use should still exist")
    public void stillExists() { CategoryApi.get(ctx.token, usedId).then().statusCode(200); }
}
