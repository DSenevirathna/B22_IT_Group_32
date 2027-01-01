package qa.automation.users;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import qa.automation.common.TestContext;
import qa.automation.common.TestData;

public class UsersUiSteps {
    private final TestContext ctx;
    private String username;
    private String purchaseDate;   // UTC, as the API returns it

    public UsersUiSteps(TestContext ctx) { this.ctx = ctx; }

    private UsersUiPage page() { return new UsersUiPage(ctx.driver); }

    @Given("a new active client exists for the user UI tests")
    public void activeClient() { username = UsersApi.registerClient(); }

    @When("I click Deactivate for that client and then Cancel")
    public void deactivateCancel() {
        page().findUser(username);
        assertTrue(page().isActive(username), "Client should start as Active");
        page().deactivateThenCancel(username);
    }

    @Then("that client should still be Active")
    public void stillActive() {
        assertFalse(page().becomesInactive(username), "Cancel deactivated the client");
        page().findUser(username);   // reload to check what was saved
        assertTrue(page().isActive(username), "Client is no longer Active");
    }

    @Given("a new client has bought a plant")
    public void clientBought() {
        ctx.itemName = TestData.unique("Auto");
        int plantId = UsersApi.createPlant(ctx.itemName);
        purchaseDate = UsersApi.buy(qa.automation.common.CommonApi.clientToken(), plantId)
                .jsonPath().getString("data.purchaseDate");
    }

    @When("that client opens My Purchases")
    public void openPurchases() { page().clientLogin("user", "User@123"); }

    @Then("the purchase date should be shown in Sri Lanka time")
    public void sriLankaTime() {
        String expected = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale.ENGLISH)
                .withZone(ZoneId.of("Asia/Colombo"))
                .format(Instant.parse(purchaseDate));
        String row = page().purchaseRow(ctx.itemName);
        assertTrue(row.contains(expected), "Expected " + expected + " but the row was: " + row);
    }
}
