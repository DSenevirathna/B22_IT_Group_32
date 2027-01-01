package qa.automation.registration;

import java.util.Map;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.not;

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

    @When("I register through the API with a unique username and email")
    public void registerValid() {
        send(data.validBody());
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
}