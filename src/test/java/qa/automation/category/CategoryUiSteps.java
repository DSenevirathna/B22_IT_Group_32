package qa.automation.category;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import qa.automation.common.TestContext;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CategoryUiSteps {
    private final TestContext ctx;
    private final CategoryTestData data;

    public CategoryUiSteps(TestContext ctx, CategoryTestData data) {
        this.ctx = ctx;
        this.data = data;
    }

    private CategoryUiPage page() { return new CategoryUiPage(ctx.driver); }

    // ---- test data ----

    @Given("a main category exists for the category UI tests")
    public void mainExists() {
        ctx.itemName = data.uniqueName();
        data.createCategory(ctx.itemName, null);
    }

    @Given("two categories exist for the category UI tests")
    public void twoExist() {
        int mainId = data.createCategory(data.uniqueName(), null);
        ctx.itemName = data.uniqueName();
        data.createCategory(ctx.itemName, mainId);
    }

    // ---- list page ----

    @When("I open the category list")
    public void openList() { page().openList(); }

    @Given("the category list is sorted by name and searched for the new category")
    public void sortedAndSearched() {
        page().openList();
        page().sortBy("name", "ascending");
        page().searchOne(ctx.itemName);
    }

    @When("I reset the category list")
    public void reset() { page().reset(); }

    @Then("all categories should be listed from page 1 in ID order")
    public void allListed() {
        int total = data.totalCategories();
        page().waitForSummary("Showing 1–" + Math.min(total, 10) + " of " + total + " categories");
        assertEquals("ascending", page().sortDirection("id"), "The list is not sorted by ID ascending");
        assertEquals("All", page().selectedParent(), "The Parent filter was not cleared");
    }

    @Then("the category search should be empty")
    public void searchBoxEmpty() {
        assertEquals("", page().searchBoxText(), "Reset did not clear the search box");
    }

    @Then("the page should show {int} categories")
    public void rowCount(int count) { assertEquals(count, page().names().size(), "Wrong number of rows on the page"); }

    @When("I search the category list for {string}")
    public void searchText(String text) { page().search(text); }

    @When("I search the category list for part of the names in lower case")
    public void searchPart() { page().search(data.base().toLowerCase()); }

    @When("I filter the category list by the parent {word}")
    public void filterByParent(String letter) { page().filterByParent(data.id(letter)); }

    // only the categories of this scenario are listed, so the whole order can be checked
    @When("I view these categories sorted by {word} in {word} order")
    public void viewSorted(String column, String direction) {
        page().openList();
        page().search(data.base());
        page().waitForSummary("Showing 1–4 of 4 categories");
        page().sortBy(column, direction);
    }

    @Then("the category list should show {string} in this order")
    public void namesShown(String letters) {
        List<String> expected = data.names(letters);
        assertEquals(expected, page().waitForNames(expected), "Wrong categories or wrong order");
    }

    @Then("the Parent column should show {string} in this order")
    public void parentsShown(String letters) {
        List<String> expected = data.names(letters);
        assertEquals(expected, page().waitForParents(expected), "Wrong order of the Parent column");
    }

    // ---- Add and Edit form ----

    @When("I choose to add a category from the category list")
    public void chooseAdd() {
        page().openList();
        page().clickAdd();
    }

    @Then("the Add Category page should open with an empty form")
    public void addPageOpens() {
        page().waitForPath("/admin/categories/add");
        page().waitForForm();
        assertTrue(page().nameFieldText().isEmpty(), "The Name field is not empty");
    }

    @When("I open the Add Category page")
    public void openAdd() { page().openAdd(); }

    private void saveForm(String name, Integer parentId) {
        page().enterName(name);
        page().selectFormParent(parentId);
        page().save();
    }

    @When("I save a main category named {string}")
    public void saveMain(String name) { saveForm(name, null); }

    @When("I save a category with the name of {word} in {word} case under the parent {word}")
    public void saveDuplicate(String letter, String nameCase, String parent) {
        String name = "lower".equals(nameCase) ? data.name(letter).toLowerCase() : data.name(letter);
        data.trackName(name);
        saveForm(name, data.id(parent));
    }

    @When("I save a main category with a space before and after its name")
    public void saveWithSpaces() {
        data.trackName(data.base());
        saveForm(" " + data.base() + " ", null);
    }

    @Then("the error {string} should be shown below the category name")
    public void nameError(String message) {
        assertEquals(message, page().nameError());
        assertTrue(page().nameErrorIsBelowField(), "The error is not below the Name field");
        page().waitForPath("/admin/categories/add");
    }

    @Then("the category should be saved as a main category without the spaces")
    public void savedTrimmed() {
        var found = data.findByName(data.base());
        assertEquals(1, found.size(), "The category was not saved with the trimmed name");
        assertEquals(data.base(), found.get(0).get("name"));
        assertNull(found.get(0).get("parentId"), "The category is not a main category");
    }

    @Then("the Parent Category dropdown should list {word} and {word} but no sub-category")
    public void onlyMainParents(String first, String second) {
        List<String> ids = page().formParentIds();
        List<String> subIds = data.subCategoryIds().stream().map(String::valueOf).toList();
        assertTrue(subIds.contains(String.valueOf(data.id("B"))), "The test's own sub-category was not found");
        assertTrue(ids.contains(String.valueOf(data.id(first))), "A main category is missing");
        assertTrue(ids.contains(String.valueOf(data.id(second))), "A main category is missing");
        assertTrue(Collections.disjoint(ids, subIds), "The dropdown lists a sub-category");
    }

    @When("I rename the category {word} to {word} and move it to the parent {word}")
    public void edit(String letter, String newLetter, String parent) {
        page().openList();
        page().clickEdit(data.name(letter));
        saveForm(data.name(newLetter), data.id(parent));
    }

    @Then("I should be back on the category list")
    public void backOnList() { page().waitForPath("/admin/categories"); }

    @Then("the category list should show {word} under the parent {word}")
    public void shownUnderParent(String letter, String parent) {
        page().waitForPath("/admin/categories");
        page().searchOne(data.name(letter));
        parentsShown(parent);
    }

    // ---- delete and the Parent filter ----

    @Then("the deleted category should not be in the list")
    public void rowGone() {
        assertTrue(page().rowIsGone(ctx.itemName), "The deleted category is still in the list");
        assertTrue(data.findByName(ctx.itemName).isEmpty(), "The deleted category still exists");
    }

    @When("I delete the new category from the list")
    public void delete() { page().delete(ctx.itemName); }

    @Given("the new category is listed in the Parent category filter")
    public void filterLists() {
        page().openList();
        assertTrue(page().parentFilterLists(ctx.itemName), "The new main category is missing from the Parent filter");
    }

    @Then("the Parent category filter should not list the deleted category")
    public void filterDropped() {
        page().clearSearchBox();
        assertTrue(page().parentFilterDropped(ctx.itemName),
                "The deleted category " + ctx.itemName + " is still in the Parent filter");
    }

    // ---- Edit page ----

    @When("I open the Edit Category page for the ID {string}")
    public void openEdit(String id) { page().openEdit(id); }

    @Then("Category not found should be shown with a Back to Categories button instead of the form")
    public void notFound() {
        boolean notFoundShown = page().notFoundIsShown();
        assertAll(
            () -> assertTrue(notFoundShown, "The \"Category not found\" message is not shown"),
            () -> assertTrue(page().backButtonIsShown(), "The \"Back to Categories\" button is not shown"),
            () -> assertFalse(page().formIsShown(), "The form is shown"));
    }
}
