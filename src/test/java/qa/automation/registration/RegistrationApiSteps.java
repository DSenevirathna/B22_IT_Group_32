package qa.automation.registration;

import java.util.Map;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import qa.automation.common.TestContext;

// Steps behind registration_api.feature. Status, message and field errors use CommonSteps.
public class RegistrationApiSteps {
    private final TestContext ctx;
    private final RegistrationTestData data;

    public RegistrationApiSteps(TestContext ctx, RegistrationTestData data) {
        this.ctx = ctx;
        this.data = data;
    }

    private void send(Map<String, String> body) {
        ctx.response = RegistrationApi.register(body);
    }

    // requests 

    @When("register through the API with a unique username and email")
    public void registerValid() {
        send(data.validBody());
    }

    @When("register through the API with an extra field {string} set to {string}")
    public void registerWithExtraField(String field, String value) {
        Map<String, String> body = data.validBody();
        body.put(field, value);
        send(body);
    }

    @When("register through the API with an empty JSON body")
    public void registerEmptyBody() {
        ctx.response = RegistrationApi.registerJson("{}");
    }

    // every other field stays valid, so only the changed field can cause an error
    @When("register through the API with {string} set to {string}")
    public void registerWithField(String field, String value) {
        Map<String, String> body = data.validBody();
        body.put(field, data.fill(value));
        send(body);
    }

    @When("register through the API with an email of {int} characters")
    public void registerWithEmailLength(int length) {
        Map<String, String> body = data.validBody();
        body.put("email", data.emailOfLength(length));
        send(body);
    }

    @When("register through the API with a unique username of {int} characters")
    public void registerWithUsernameLength(int length) {
        Map<String, String> body = data.validBody();
        data.username = data.usernameOfLength(length);
        body.put("username", data.username);
        send(body);
    }

    @When("register through the API with a unique username surrounded by spaces")
    public void registerWithSpacedUsername() {
        Map<String, String> body = data.validBody();
        body.put("username", "  " + data.username + "  ");
        send(body);
    }

    @When("register through the API with password {string} and confirm password {string}")
    public void registerWithPasswords(String password, String confirmPassword) {
        Map<String, String> body = data.validBody();
        body.put("password", password);
        body.put("confirmPassword", confirmPassword);
        send(body);
    }

    @When("register through the API with username {string} and password {string}")
    public void registerWithUsernameAndPassword(String username, String password) {
        Map<String, String> body = data.validBody();
        body.put("username", username);
        body.put("password", password);
        body.put("confirmPassword", password);
        send(body);
    }

    @When("log in to the Client API with the newly registered account")
    public void loginWithNewAccount() {
        ctx.response = RegistrationApi.clientLogin(data.username, data.password);
    }

    // checks

    @Then("the registered account should have role {string} and status {string}")
    public void accountRoleAndStatus(String role, String status) {
        ctx.response.then()
                .body("data.role", equalTo(role))
                .body("data.status", equalTo(status));
    }

    @Then("the registration response should not contain a password or token")
    public void noSecretsReturned() {
        ctx.response.then()
                .body("data", not(hasKey("password")))
                .body("data", not(hasKey("confirmPassword")))
                .body("data", not(hasKey("token")));
    }
    
    @Then("the registered username should be the one sent, without the spaces")
    public void usernameTrimmed() {
        ctx.response.then().body("data.username", equalTo(data.username));
    }

    @Then("the registered username should be the one sent")
    public void usernameAsSent() {
        ctx.response.then().body("data.username", equalTo(data.username));
    }
    
    @Then("the registration response should have no error for {string}")
    public void noErrorFor(String field) {
        ctx.response.then().body("errors." + field, nullValue());
    }
}