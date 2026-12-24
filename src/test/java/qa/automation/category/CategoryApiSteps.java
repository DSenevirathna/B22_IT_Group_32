package qa.automation.category;

import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import qa.automation.common.CommonApi;
import qa.automation.common.TestContext;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.*;

/** Java methods behind the Category Management API scenario lines. */
public class CategoryApiSteps {
    private final TestContext ctx;

    // data created by this scenario (removed again in cleanUp)
    private final Deque<Integer> createdCategoryIds = new ArrayDeque<>();
    private final List<Integer> createdPlantIds = new ArrayList<>();
    private final List<Integer> subCategoryIds = new ArrayList<>();
    private final List<String> subCategoryNames = new ArrayList<>();
    private Integer mainCategoryId;
    private Integer subCategoryId;
    private String mainCategoryName;
    private String subCategoryName;
    private String createdName;
    private String searchText;

    public CategoryApiSteps(TestContext ctx) { this.ctx = ctx; }

    // ---------- shared with CategoryUiSteps ----------
    Integer mainCategoryId() { return mainCategoryId; }
    Integer subCategoryId() { return subCategoryId; }
    String mainCategoryName() { return mainCategoryName; }
    String subCategoryName() { return subCategoryName; }
    List<String> subCategoryNames() { return subCategoryNames; }
    String createdName() { return createdName; }
    String searchText() { return searchText; }

    /** Registers a category created through the UI so cleanUp deletes it. */
    void track(int categoryId) { createdCategoryIds.push(categoryId); }

    String token() {
        if (ctx.token == null) ctx.token = CommonApi.adminToken();
        return ctx.token;
    }

    private int createCategory(String name, Integer parentId) {
        Response r = CategoryApi.create(token(), name, parentId);
        r.then().statusCode(201);
        int id = r.path("data.id");
        createdCategoryIds.push(id);
        return id;
    }

    /** Sends a create request for the scenario under test and remembers the category if the app saved it. */
    private void sendCreate(String name, Integer parentId) {
        ctx.response = CategoryApi.create(token(), name, parentId);
        if (ctx.response.statusCode() == 201) createdCategoryIds.push(ctx.response.path("data.id"));
    }

    private List<Map<String, Object>> listed() { return CategoryApi.records(ctx.response); }

    // ---------- Given ----------

    @Given("a main category with a unique name exists")
    public void mainCategoryWithUniqueName() {
        createdName = CategoryApi.uniqueName("Cm");
        mainCategoryName = createdName;
        mainCategoryId = createCategory(createdName, null);
    }

    @Given("a main category with {int} sub-category/sub-categories exists")
    public void mainCategoryWithSubCategories(int count) {
        mainCategoryName = CategoryApi.uniqueName("Cm");
        mainCategoryId = createCategory(mainCategoryName, null);
        for (int i = 0; i < count; i++) {
            String name = CategoryApi.uniqueName("Cs");
            subCategoryNames.add(name);
            subCategoryIds.add(createCategory(name, mainCategoryId));
        }
    }

    @Given("a sub-category exists")
    public void subCategoryExists() {
        mainCategoryName = CategoryApi.uniqueName("Cm");
        mainCategoryId = createCategory(mainCategoryName, null);
        subCategoryName = CategoryApi.uniqueName("Cs");
        subCategoryId = createCategory(subCategoryName, mainCategoryId);
    }

    @Given("a sub-category with {int} plant(s) exists")
    public void subCategoryWithPlants(int count) {
        subCategoryExists();
        for (int i = 0; i < count; i++) {
            Response r = CategoryApi.createPlant(token(), "CM Plant " + CategoryApi.uniqueName("Pl"), subCategoryId);
            r.then().statusCode(201);
            createdPlantIds.add(r.path("data.id"));
        }
    }

    @Given("3 main categories sharing a unique search token exist, created out of name order")
    public void threeCategoriesOutOfNameOrder() {
        searchText = CategoryApi.uniqueDigits7();
        // created C, A, B so that ID order and name order are different
        for (String first : new String[]{"Cq", "Aq", "Bq"}) {
            createCategory(first + searchText, null);
        }
    }

    @Given("2 main categories with 1 sub-category each, sharing a unique search token, exist")
    public void twoMainsWithOneSubEach() {
        searchText = CategoryApi.uniqueDigits7();
        int ap = createCategory("Ap" + searchText, null);
        int bp = createCategory("Bp" + searchText, null);
        // sub-categories created out of parent order: Sb (parent Bp) before Sa (parent Ap)
        createCategory("Sb" + searchText, bp);
        createCategory("Sa" + searchText, ap);
    }

    // ---------- When ----------

    @When("I search categories for that token sorted by name ascending")
    public void searchTokenSortedByName() {
        ctx.response = CategoryApi.list(token(),
                Map.of("search", searchText, "sortBy", "name", "sortDir", "asc", "size", 100));
    }

    @When("I request the main category list")
    public void requestMainCategories() { ctx.response = CategoryApi.mainCategories(token()); }

    @When("I request the sub-category list")
    public void requestSubCategories() { ctx.response = CategoryApi.subCategories(token()); }

    @When("I create a category with a unique name under parent ID {int}")
    public void createUnderParentId(int parentId) {
        sendCreate(CategoryApi.uniqueName("Np"), parentId);
    }

    @When("I request the category list with no parameters")
    public void requestDefaultList() {
        ctx.response = CategoryApi.list(token(), Map.of());
    }

    @When("I search categories for part of that name in upper case")
    public void searchPartOfNameUpperCase() {
        searchText = createdName.substring(1, 7).toUpperCase();
        ctx.response = CategoryApi.list(token(), Map.of("search", searchText, "size", 100));
    }

    @When("I search categories for {string}")
    public void searchCategories(String text) {
        searchText = text;
        ctx.response = CategoryApi.list(token(), Map.of("search", text, "size", 100));
    }

    @When("I filter categories by that main category")
    public void filterByMainCategory() {
        ctx.response = CategoryApi.list(token(), Map.of("parentId", mainCategoryId, "size", 100));
    }

    @When("I create a category named {string} with no parent")
    public void createWithNoParent(String name) { sendCreate(name, null); }

    @When("I create a main category with the same name in different case")
    public void createSameNameDifferentCase() {
        String swapped = createdName.chars()
                .mapToObj(c -> String.valueOf((char) (Character.isUpperCase(c) ? Character.toLowerCase(c) : Character.toUpperCase(c))))
                .collect(Collectors.joining());
        sendCreate(swapped, null);
    }

    @When("I create a category named {string} under that sub-category")
    public void createUnderSubCategory(String name) { sendCreate(name, subCategoryId); }

    @When("I create a main category with a unique 10-character name surrounded by spaces")
    public void createNameWithSpaces() {
        createdName = CategoryApi.uniqueName("Tr");
        sendCreate("  " + createdName + "  ", null);
    }

    @When("I request the category with ID {int}")
    public void requestCategoryById(int id) { ctx.response = CategoryApi.getById(token(), id); }

    @When("I delete that main category")
    public void deleteMainCategory() { ctx.response = CategoryApi.delete(token(), mainCategoryId); }

    @When("I delete that sub-category")
    public void deleteSubCategory() { ctx.response = CategoryApi.delete(token(), subCategoryId); }

    // ---------- Then ----------

    @Then("the category list should have at most {int} records")
    public void listHasAtMost(int max) {
        int n = listed().size();
        assertTrue(n <= max, "Expected at most " + max + " records but got " + n);
    }

    @Then("the category list should be sorted by ID ascending")
    public void listSortedByIdAscending() {
        List<Integer> ids = listed().stream().map(CategoryApi::idOf).toList();
        assertEquals(ids.stream().sorted().toList(), ids, "IDs are not in ascending order");
    }

    @Then("every category in the list should have a name containing the search text, ignoring case")
    public void everyNameContainsSearchText() {
        for (Map<String, Object> c : listed()) {
            String name = String.valueOf(c.get("name"));
            assertTrue(name.toLowerCase().contains(searchText.toLowerCase()),
                    "'" + name + "' does not contain '" + searchText + "'");
        }
    }

    @Then("the category list should contain the created category")
    public void listContainsCreatedCategory() {
        List<Integer> ids = listed().stream().map(CategoryApi::idOf).toList();
        assertTrue(ids.contains(mainCategoryId), "Category " + mainCategoryId + " not found in " + ids);
    }

    @Then("the category list should contain only the {int} sub-categories of that main category")
    public void listContainsOnlyTheSubCategories(int count) {
        List<Map<String, Object>> records = listed();
        for (Map<String, Object> c : records) {
            assertEquals(mainCategoryId, CategoryApi.parentIdOf(c), "Wrong parent for category " + c);
        }
        List<Integer> ids = records.stream().map(CategoryApi::idOf).sorted().toList();
        assertEquals(count, ids.size(), "Unexpected number of sub-categories: " + ids);
        assertEquals(subCategoryIds.stream().sorted().toList(), ids);
    }

    @Then("the category list should be empty")
    public void listIsEmpty() {
        assertTrue(listed().isEmpty(), "Expected no categories but got " + listed());
    }

    @Then("the category names should be in the order {string}, {string}, {string} followed by the token")
    public void namesInOrder(String first, String second, String third) {
        List<String> names = listed().stream().map(c -> String.valueOf(c.get("name"))).toList();
        assertEquals(List.of(first + searchText, second + searchText, third + searchText), names);
    }

    @Then("the list should contain that main category but not its sub-category")
    public void containsMainNotSub() {
        List<Map<String, Object>> records = listed();
        List<Integer> ids = records.stream().map(CategoryApi::idOf).toList();
        assertTrue(ids.contains(mainCategoryId), "Main category " + mainCategoryId + " missing from " + ids);
        assertFalse(ids.contains(subCategoryId), "Sub-category " + subCategoryId + " should not be listed");
        for (Map<String, Object> c : records) {
            assertNull(CategoryApi.parentIdOf(c), "Not a main category: " + c);
        }
    }

    @Then("the list should contain that sub-category but not its main category")
    public void containsSubNotMain() {
        List<Integer> ids = listed().stream().map(CategoryApi::idOf).toList();
        assertTrue(ids.contains(subCategoryId), "Sub-category " + subCategoryId + " missing from " + ids);
        assertFalse(ids.contains(mainCategoryId), "Main category " + mainCategoryId + " should not be listed");
        List<Integer> mainIds = CategoryApi.records(CategoryApi.mainCategories(token()))
                .stream().map(CategoryApi::idOf).toList();
        List<Integer> overlap = ids.stream().filter(mainIds::contains).toList();
        assertTrue(overlap.isEmpty(), "Main categories found in the sub-category list: " + overlap);
    }

    @Then("the created category name should be the name without spaces")
    public void createdNameIsTrimmed() {
        ctx.response.then().body("data.name", equalTo(createdName));
    }

    // ---------- clean-up ----------

    @After("@cm")
    public void cleanUp() {
        if (createdPlantIds.isEmpty() && createdCategoryIds.isEmpty()) return;
        String token = token();
        for (Integer id : createdPlantIds) {
            try { CategoryApi.deletePlant(token, id); } catch (Exception ignored) { }
        }
        // newest first, so sub-categories go before their main category
        while (!createdCategoryIds.isEmpty()) {
            try { CategoryApi.delete(token, createdCategoryIds.pop()); } catch (Exception ignored) { }
        }
    }
}
