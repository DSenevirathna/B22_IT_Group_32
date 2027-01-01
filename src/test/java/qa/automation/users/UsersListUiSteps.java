package qa.automation.users;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import qa.automation.common.CommonApi;
import qa.automation.common.TestContext;
import java.util.List;
import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

public class UsersListUiSteps {
    private final TestContext ctx;

    public UsersListUiSteps(TestContext ctx) { this.ctx = ctx; }

    private UsersListPage page() { return new UsersListPage(ctx.driver); }

    @Given("one active and one inactive client exist")
    public void bothStatuses() {
        String inactive = UsersApi.registerClient();
        UsersApi.registerClient();
        String admin = CommonApi.adminToken();
        int id = given().header("Authorization", "Bearer " + admin).queryParam("search", inactive)
                .get("/api/admin/users").then().statusCode(200).extract().path("data.content[0].id");
        given().header("Authorization", "Bearer " + admin)
                .patch("/api/admin/users/" + id + "/deactivate").then().statusCode(200);
    }

    @When("I open the Users page")
    public void openPage() { page().openList(); }

    @Then("the Users page should show the client list with its columns")
    public void clientList() {
        String text = page().pageText();
        for (String column : List.of("Username", "Full Name", "Email", "Registered Date", "Status", "Action")) {
            assertTrue(text.contains(column), "Missing column " + column);
        }
        List<List<String>> rows = page().rows();
        assertEquals(10, rows.size(), "Rows on the first page");
        assertTrue(rows.stream().noneMatch(r -> r.get(0).equals("admin")), "The admin account is listed");
        assertTrue(text.matches("(?s).*Showing 1.10 of \\d+ users.*"), "Pagination summary is missing");
        assertTrue(UsersListPage.ordered(rows, "Registered Date", "desc"), "Not newest first");
    }

    @Then("the status badges should be green for Active and grey for Inactive")
    public void badges() {
        int[] green = rgb(page().badgeColour("Active"));
        int[] grey = rgb(page().badgeColour("Inactive"));
        assertTrue(green[1] > green[0] + 40 && green[1] > green[2] + 20, "Active badge is not green");
        assertTrue(Math.abs(grey[0] - grey[1]) < 30 && Math.abs(grey[1] - grey[2]) < 30,
                "Inactive badge is not grey");
    }

    private int[] rgb(String css) {
        String[] parts = css.replaceAll("[^0-9,.]", "").split(",");
        return new int[] { Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2]) };
    }

    @When("I search users for {string}")
    public void search(String text) { page().search(text); }

    @Then("every row on the Users page should contain {string}")
    public void rowsContain(String text) {
        String wanted = text.toLowerCase();
        assertTrue(page().becomes(rows -> !rows.isEmpty() && rows.stream().allMatch(r ->
                r.get(0).toLowerCase().contains(wanted) || r.get(2).toLowerCase().contains(wanted)), 10),
                "Rows do not all match " + text + ": " + page().rows());
    }

    @Then("the Users page should show {string}")
    public void shows(String text) { page().waitForText(text); }

    @Then("the status filter should be {string}")
    public void filterIs(String option) {
        assertEquals(option, page().statusFilter().getFirstSelectedOption().getText().trim());
    }

    @When("I filter users by {string}")
    public void filter(String status) { page().filter(status); }

    @Then("only {string} users should be shown")
    public void only(String status) {
        assertTrue(page().becomes(rows -> !rows.isEmpty()
                && rows.stream().allMatch(r -> r.get(4).equals(status)), 10),
                "Not only " + status + ": " + page().rows());
    }

    @Then("the Users page should show both statuses")
    public void both() {
        assertTrue(page().becomes(rows -> rows.stream().anyMatch(r -> r.get(4).equals("Active"))
                && rows.stream().anyMatch(r -> r.get(4).equals("Inactive")), 10), "Both statuses not shown");
    }

    @Then("the users should be ordered by {string} {string}")
    public void orderedBy(String column, String direction) {
        assertTrue(page().becomes(rows -> UsersListPage.ordered(rows, column, direction), 10),
                "Wrong order for " + column + " " + direction);
    }

    // a heading may need two clicks to reach the wanted direction
    @Then("sorting by {string} {string} should work")
    public void sorting(String column, String direction) {
        page().clickHeading(column);
        if (page().becomes(rows -> UsersListPage.ordered(rows, column, direction), 3)) return;
        page().clickHeading(column);
        orderedBy(column, direction);
    }

    @When("a guest opens the Users page")
    public void guestOpens() { page().open("/admin/users"); }

    @Then("the Admin login page should be shown without any user data")
    public void loginShown() {
        page().waitForText("Login");
        assertTrue(ctx.driver.getCurrentUrl().contains("/admin/login"), "URL: " + ctx.driver.getCurrentUrl());
        assertTrue(page().rows().isEmpty(), "User rows are visible");
    }
}
