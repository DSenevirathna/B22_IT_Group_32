package qa.automation.registration;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.openqa.selenium.WebElement;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import qa.automation.common.CommonApi;
import qa.automation.common.Config;
import qa.automation.common.TestContext;

// Steps behind registration_ui.feature. Locators stay in RegistrationUiPage.
public class RegistrationUiSteps {
    private static final List<String> FIELDS = List.of("Full Name", "Email", "Username", "Password", "Confirm Password");

    private final TestContext ctx;
    private final RegistrationTestData data;

    public RegistrationUiSteps(TestContext ctx, RegistrationTestData data) {
        this.ctx = ctx;
        this.data = data;
    }

    private RegistrationUiPage page() {
        return new RegistrationUiPage(ctx.driver);
    }

    // setup

    @Given("the default client is logged in to the Client App for the registration tests")
    public void defaultClientLoggedIn() {
        page().clientLogin(Config.CLIENT_USER, Config.CLIENT_PASS);
    }

    // created through the API and deactivated by the Admin, so the scenario owns its data
    @Given("an inactive client account exists for the registration tests")
    public void inactiveClientExists() {
        RegistrationApi.register(data.validBody()).then().statusCode(201);
        String adminToken = CommonApi.adminToken();
        RegistrationApi.deactivate(adminToken, RegistrationApi.findUserId(adminToken, data.username));
    }
    // actions
    @When("open the registration page")
    public void openRegistrationPage() {
        page().openRegistration();
    }

    // no wait for the form here: a logged-in Client is sent away from this page
    @When("go to the registration page address")
    public void goToRegistrationAddress() {
        page().open("/client/register");
    }

    @When("type {string} in the registration Password and Confirm Password fields")
    public void typePasswords(String password) {
        page().type("Password", password);
        page().type("Confirm Password", password);
    }

    @When("submit the registration form with valid unique details")
    public void submitValid() {
        data.validBody();
        page().openRegistration();
        page().fill(RegistrationTestData.FULL_NAME, data.email, data.username, data.password, data.password);
        page().submit();
    }

    @When("submit the registration form without filling any field")
    public void submitEmpty() {
        page().openRegistration();
        page().submit();
    }

    // "{unique}" in a value becomes this scenario's unique number, reruns never clash
    @When("submit the registration form with full name {string}, email {string}, username {string}, password {string} and confirm password {string}")
    public void submitWith(String fullName, String email, String username, String password, String confirmPassword) {
        page().openRegistration();
        page().fill(data.fill(fullName), data.fill(email), data.fill(username), password, confirmPassword);
        page().submit();
    }

        @When("submit the registration form with the username of the inactive client")
    public void submitWithInactiveUsername() {
        page().openRegistration();
        page().fill("New Person", "new" + data.suffix + "@test.com", data.username, data.password, data.password);
        page().submit();
    }

    // checks
    @Then("the registration page title should be {string}")
    public void titleShouldBe(String title) {
        assertEquals(title, page().title());
    }

    @Then("every registration field should be shown and marked as mandatory")
    public void allFieldsMandatory() {
        for (String field : FIELDS) {
            assertTrue(page().isMarkedMandatory(field), field + " should be marked with *");
        }
    }

    @Then("the registration Password and Confirm Password fields should mask the input")
    public void passwordsMasked() {
        assertEquals("password", page().inputType("Password"));
        assertEquals("password", page().inputType("Confirm Password"));
    }

    @Then("the Client login page should open")
    public void onClientLoginPage() {
        page().waitForPath("/client/login");
    }

    @Then("the login card should show the registration message {string}")
    public void loginCardMessage(String message) {
        assertEquals(message, page().loginCardMessage());
    }

    @Then("the header should show the Login and Register links")
    public void headerShowsGuestLinks() {
        assertTrue(page().headerShows("Login"), "Login link should be shown");
        assertTrue(page().headerShows("Register"), "Register link should be shown");
    }

    @Then("the header should not show a username, My Purchases or Logout")
    public void headerHidesClientItems() {
        assertFalse(page().headerShows("username"), "No username should be shown");
        assertFalse(page().headerShows("My Purchases"), "My Purchases should not be shown");
        assertFalse(page().headerShows("Logout"), "Logout should not be shown");
    }

    @Then("the registration field {string} should show the error {string}")
    public void fieldError(String field, String message) {
        assertEquals(message, page().errorFor(field));
    }

    @Then("every registration field should show its required message")
    public void allRequiredMessages() {
        assertEquals("Full name is required", page().errorFor("Full Name"));
        assertEquals("Email is required", page().errorFor("Email"));
        assertEquals("Username is required", page().errorFor("Username"));
        assertEquals("Password is required", page().errorFor("Password"));
        assertEquals("Please confirm your password", page().errorFor("Confirm Password"));
    }

    @Then("the registration page should still be shown")
    public void stillOnRegistrationPage() {
        assertTrue(page().isOnRegistrationPage(), "The browser should stay on /client/register");
    }
    
    @Then("the browser should be redirected to the Plant Catalog")
    public void redirectedToCatalog() {
        page().waitForPath("/client/plants");
    }

    @Then("the Admin Users list should show the new client as Active")
    public void adminSeesNewClient() {
        WebElement row = page().adminUserRow(data.username);
        assertEquals(RegistrationTestData.FULL_NAME, RegistrationUiPage.cell(row, "user-fullname"));
        assertEquals(data.email, RegistrationUiPage.cell(row, "user-email"));
        assertEquals("Active", RegistrationUiPage.cell(row, "user-status"));
    }
}