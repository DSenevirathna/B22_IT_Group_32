package qa.automation.category;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import qa.automation.common.TestContext;
import static org.hamcrest.Matchers.empty;

public class CategoryApiSteps {
    private final TestContext ctx;
    private final CategoryTestData data;
    private int mainId;

    public CategoryApiSteps(TestContext ctx, CategoryTestData data) {
        this.ctx = ctx;
        this.data = data;
    }

    private void createSub(String name) {
        ctx.response = CategoryApi.create(ctx.token, name, mainId);
        data.track(ctx.response);
    }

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
}
