package qa.automation.users;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.specification.RequestSpecification;
import qa.automation.common.TestContext;
import java.text.Collator;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

public class UsersAdminApiSteps {
    private final TestContext ctx;

    public UsersAdminApiSteps(TestContext ctx) { this.ctx = ctx; }

    private RequestSpecification auth() {
        return given().header("Authorization", "Bearer " + ctx.token);
    }

    private List<String> column(String field) {
        return ctx.response.jsonPath().getList("data.content." + field, String.class);
    }

    @When("the admin requests the user list with {string} set to {string}")
    public void list(String name, String value) {
        RequestSpecification request = auth();
        if (!name.isEmpty()) request.queryParam(name, value);
        ctx.response = request.get("/api/admin/users");
    }

    @When("the admin requests the user list sorted by username ascending")
    public void sorted() {
        ctx.response = auth().queryParam("sortBy", "username").queryParam("sortDir", "asc")
                .get("/api/admin/users");
    }

    @Then("the default user list should hold up to 10 clients, newest first")
    public void defaultList() {
        List<String> names = column("username");
        assertFalse(names.isEmpty(), "No users returned");
        assertTrue(names.size() <= 10, "More than 10 users returned");
        assertFalse(names.contains("admin"), "The admin account is listed");
        for (String field : List.of("fullName", "email", "status", "registeredAt")) {
            assertTrue(column(field).stream().allMatch(v -> v != null), "Missing " + field);
        }
        List<Instant> dates = column("registeredAt").stream().map(Instant::parse).toList();
        for (int i = 1; i < dates.size(); i++) {
            assertFalse(dates.get(i).isAfter(dates.get(i - 1)), "Not newest first: " + dates);
        }
    }

    @Then("every listed user should contain {string} in the username or email")
    public void matches(String text) {
        List<String> names = column("username");
        List<String> emails = column("email");
        assertFalse(names.isEmpty(), "Search returned nothing");
        String wanted = text.toLowerCase();
        for (int i = 0; i < names.size(); i++) {
            assertTrue(names.get(i).toLowerCase().contains(wanted)
                    || emails.get(i).toLowerCase().contains(wanted), "Wrong match: " + names.get(i));
        }
    }

    @Then("every listed user should be inactive")
    public void allInactive() {
        assertTrue(column("status").stream().allMatch("INACTIVE"::equalsIgnoreCase),
                "Statuses: " + column("status"));
    }

    @Then("the usernames should be in A to Z order")
    public void aToZ() {
        List<String> names = column("username");
        Collator order = Collator.getInstance(Locale.ENGLISH);
        order.setStrength(Collator.SECONDARY);
        assertEquals(names.stream().sorted(order::compare).toList(), names);
    }

    @Then("the user list should be empty")
    public void empty() { assertTrue(column("username").isEmpty()); }

    @Then("the user list error should start with {string}")
    public void errorStartsWith(String start) {
        String message = ctx.response.jsonPath().getString("message");
        assertTrue(message != null && message.startsWith(start), "Message was: " + message);
    }

    @When("a guest calls {string} on {string}")
    public void guestCall(String method, String path) {
        ctx.response = given().request(method, path);
    }

    @When("the logged-in client calls {string} on {string}")
    public void clientCall(String method, String path) {
        ctx.response = auth().request(method, path);
    }
}
