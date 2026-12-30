package qa.automation.category;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import qa.automation.common.TestContext;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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

    @When("I sort the category list by name")
    public void sortByName() { page().sortByName(); }

    @When("I search the category list for the new category")
    public void searchNew() { page().searchOne(ctx.itemName); }

    @When("I reset the category list")
    public void reset() { page().reset(); }

    @When("I clear the category search box")
    public void clearSearch() { page().clearSearchBox(); }

    @Then("all categories should be listed from page 1 in ID order")
    public void allListed() {
        int total = data.totalCategories();
        page().waitForSummary("Showing 1–" + Math.min(total, 10) + " of " + total + " categories");
        assertEquals("ascending", page().idSortDirection(), "The list is not sorted by ID ascending");
        assertEquals("All", page().selectedParent(), "The Parent filter was not cleared");
    }

    @Then("the category search box should be empty")
    public void searchBoxEmpty() {
        assertEquals("", page().searchBoxText(), "Reset did not clear the search box");
    }

    // ---- delete and the Parent filter ----

    @When("I delete the new category from the list")
    public void delete() { page().delete(ctx.itemName); }

    @Then("the Parent category filter should list the new category")
    public void filterLists() {
        assertTrue(page().parentFilterLists(ctx.itemName), "The new main category is missing from the Parent filter");
    }

    @Then("the Parent category filter should not list the deleted category")
    public void filterDropped() {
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
