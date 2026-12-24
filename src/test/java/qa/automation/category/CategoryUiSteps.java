package qa.automation.category;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import qa.automation.common.TestContext;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Java methods behind the Category Management UI scenario lines.
 * Test data is created through the API (CategoryApiSteps), which also deletes it after each scenario.
 */
public class CategoryUiSteps {
    private final TestContext ctx;
    private final CategoryApiSteps data;
    private CategoryPages page;

    private String searchText;   // what was typed in the search box
    private String uiName;       // a name typed into the Add / Edit form

    public CategoryUiSteps(TestContext ctx, CategoryApiSteps data) {
        this.ctx = ctx;
        this.data = data;
    }

    private CategoryPages page() {
        if (page == null) page = new CategoryPages(ctx.driver);
        return page;
    }

    // ---------- When: list page ----------

    @When("I open the category list page")
    public void openListPage() { page().openList(); }

    @When("I search the category list page for {string}")
    public void searchListFor(String text) {
        searchText = text;
        page().search(text);
    }

    @When("I search the category list page for part of that name in lower case")
    public void searchPartOfNameLowerCase() {
        searchListFor(data.createdName().substring(1, 7).toLowerCase());
    }

    @When("I search the category list page for that token")
    public void searchListForToken() { searchListFor(data.searchText()); }

    @When("I choose that main category in the parent filter")
    public void chooseParentFilter() { page().selectParentFilter(data.mainCategoryName()); }

    @When("I click the {string} column header")
    public void clickColumnHeader(String column) { page().clickColumnHeader(column); }

    @When("I click the Add Category button")
    public void clickAddCategory() { page().clickAddCategory(); }

    @When("I delete that main category in the list and confirm")
    public void deleteMainCategoryInList() {
        String name = data.mainCategoryName();
        searchListFor(name);
        page().waitForRowNames(List.of(name));
        page().clickRowAction(name, "Delete");
        page().confirmDelete();
    }

    @When("I edit that sub-category in the list and give it a new unique name")
    public void editSubCategoryInList() {
        String name = data.subCategoryName();
        searchListFor(name);
        page().waitForRowNames(List.of(name));
        page().clickRowAction(name, "Edit");
        page().waitForUrl("/admin/categories/edit/" + data.subCategoryId());
        uiName = CategoryApi.uniqueName("Ed");
        page().enterCategoryName(uiName);
        page().save();
    }

    // ---------- When: Add / Edit page ----------

    @When("I open the Add Category page")
    public void openAddPage() { page().openAddPage(); }

    @When("I open the edit page for category ID {int}")
    public void openEditPage(int id) { page().openEditPage(id); }

    @When("I save the category form with the name {string}")
    public void saveFormWithName(String name) {
        page().enterCategoryName(name);
        page().save();
    }

    @When("I save the category form with the existing name in different case")
    public void saveFormWithExistingNameDifferentCase() {
        StringBuilder swapped = new StringBuilder();
        for (char c : data.createdName().toCharArray()) {
            swapped.append(Character.isUpperCase(c) ? Character.toLowerCase(c) : Character.toUpperCase(c));
        }
        saveFormWithName(swapped.toString());
    }

    @When("I save the category form with a unique name surrounded by spaces")
    public void saveFormWithSpaces() {
        uiName = CategoryApi.uniqueName("Ui");
        saveFormWithName("  " + uiName + "  ");
    }

    // ---------- Then ----------

    @Then("the browser should show the {string} page")
    public void browserShows(String path) { page().waitForUrl(path); }

    @Then("the category list page should have no rows")
    public void listPageHasNoRows() { page().waitForRowNames(List.of()); }

    @Then("the category list page should show only names containing the search text")
    public void onlyNamesContainingSearchText() {
        page().waitForRowsMatching(searchText);
        List<String> names = page().rowNames();
        assertFalse(names.isEmpty(), "No categories are listed for '" + searchText + "'");
        for (String n : names) {
            assertTrue(n.toLowerCase().contains(searchText.toLowerCase()),
                    "'" + n + "' does not contain '" + searchText + "'");
        }
    }

    @Then("the category list page should include the created category")
    public void listIncludesCreatedCategory() {
        assertTrue(page().rowNames().contains(data.createdName()),
                data.createdName() + " is not listed: " + page().rowNames());
    }

    @Then("the category list page should show only the sub-categories of that main category")
    public void onlySubCategoriesOfMain() {
        page().waitForRowNamesInAnyOrder(data.subCategoryNames());
        for (String parent : page().rowParents()) {
            assertEquals(data.mainCategoryName(), parent, "Wrong parent shown in the Parent column");
        }
    }

    @Then("the category list page rows should be in the order {string}")
    public void rowsInOrder(String prefixes) {
        List<String> expected = Arrays.stream(prefixes.split(","))
                .map(p -> p.trim() + data.searchText()).toList();
        page().waitForRowNames(expected);
    }

    @Then("the parent dropdown should list that main category but not its sub-category")
    public void parentDropdownListsMainOnly() {
        List<String> options = page().parentDropdownOptions();
        assertEquals("None (main category)", options.get(0), "First option of the Parent Category dropdown");
        assertTrue(options.contains(data.mainCategoryName()), data.mainCategoryName() + " missing from " + options);
        assertFalse(options.contains(data.subCategoryName()), data.subCategoryName() + " should not be listed");
    }

    @Then("the new category should be saved as a main category without the spaces")
    public void savedWithoutSpaces() {
        Response r = CategoryApi.list(data.token(), Map.of("search", uiName, "size", 100));
        List<Map<String, Object>> found = CategoryApi.records(r).stream()
                .filter(c -> uiName.equals(c.get("name"))).toList();
        assertEquals(1, found.size(), "Expected exactly one category named '" + uiName + "'");
        data.track(CategoryApi.idOf(found.get(0)));
        assertNull(CategoryApi.parentIdOf(found.get(0)), "The new category should be a main category");
    }

    @Then("that sub-category should now have the new name")
    public void subCategoryRenamed() {
        String name = CategoryApi.getById(data.token(), data.subCategoryId()).path("data.name");
        assertEquals(uiName, name);
    }

    @Then("that main category should no longer exist")
    public void mainCategoryDeleted() {
        int status = CategoryApi.getById(data.token(), data.mainCategoryId()).statusCode();
        assertEquals(404, status, "The category still exists after deleting it");
    }
}
