package qa.automation.users;

import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import qa.automation.common.BasePage;
import qa.automation.common.CommonApi;
import qa.automation.common.TestContext;
import java.time.Duration;
import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

public class UsersStatusUiSteps {
    private static final By ROW = By.xpath("//table//tbody/tr[td[1][normalize-space()='user']]");
    private static final By DIALOG = By.cssSelector("[data-testid='confirm-dialog']");
    private final TestContext ctx;
    private WebDriver clientWindow;

    public UsersStatusUiSteps(TestContext ctx) { this.ctx = ctx; }

    private WebDriverWait waitFor(WebDriver driver) {
        return new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @Given("the account user is {string}")
    public void accountIs(String status) {
        String admin = CommonApi.adminToken();
        int id = given().header("Authorization", "Bearer " + admin)
                .queryParam("search", "user").queryParam("size", 100)
                .get("/api/admin/users").then().statusCode(200)
                .extract().path("data.content.find { it.username == 'user' }.id");
        // returns 409 if the status is already right, which is fine
        given().header("Authorization", "Bearer " + admin)
                .patch("/api/admin/users/" + id + (status.equals("Active") ? "/activate" : "/deactivate"));
    }

    @Given("I find user on the Users page")
    public void findUser() {
        UsersListPage page = new UsersListPage(ctx.driver);
        page.openList();
        page.search("user");
        waitFor(ctx.driver).until(ExpectedConditions.visibilityOfElementLocated(ROW));
    }

    private WebElement rowButton(String label) {
        return ctx.driver.findElement(ROW)
                .findElement(By.xpath(".//button[normalize-space()='" + label + "']"));
    }

    @When("I press {string} on the row of user")
    public void press(String label) { rowButton(label).click(); }

    @Then("the confirmation should ask {string}")
    public void asks(String question) { new UsersListPage(ctx.driver).waitForText(question); }

    @When("I confirm the dialog")
    public void confirm() {
        // Bootstrap ignores clicks until the opening animation ends
        waitFor(ctx.driver).until(d ->
                "confirm-dialog".equals(d.switchTo().activeElement().getDomAttribute("id")));
        ctx.driver.findElement(By.cssSelector("[data-testid='confirm-ok']")).click();
    }

    @Then("no confirmation dialog should appear")
    public void noDialog() {
        assertTrue(ctx.driver.findElements(DIALOG).stream().noneMatch(WebElement::isDisplayed),
                "A confirmation dialog appeared");
    }

    @Then("the row of user should show {string} with the action {string}")
    public void rowShows(String status, String action) {
        By cell = By.xpath("//table//tbody/tr[td[1][normalize-space()='user']]/td[5][normalize-space()='" + status + "']");
        waitFor(ctx.driver).until(ExpectedConditions.visibilityOfElementLocated(cell));
        assertTrue(rowButton(action).isDisplayed());
    }

    @Then("the row of user should offer no other action")
    public void onlyOneAction() {
        assertEquals(1, ctx.driver.findElement(ROW).findElements(By.cssSelector("button, a")).size(),
                "Extra actions on the row");
    }

    @Given("user is logged in to the Client App in a second window")
    public void secondWindow() {
        clientWindow = new ChromeDriver();
        new UsersUiPage(clientWindow).clientLogin("user", "User@123");
    }

    @Then("reloading the client window should show the login page with {string}")
    public void sessionEnded(String message) {
        clientWindow.navigate().refresh();
        waitFor(clientWindow).until(ExpectedConditions.urlContains("/client/login"));
        waitFor(clientWindow).until(ExpectedConditions.textToBePresentInElementLocated(By.tagName("body"), message));
    }

    @When("a guest logs in to the Client App with password {string}")
    public void guestLogin(String password) {
        new LoginForm(ctx.driver).submit("user", password);
    }

    // field and clickButton are protected in BasePage, so they are used from a subclass
    private static class LoginForm extends BasePage {
        LoginForm(WebDriver driver) { super(driver); }

        void submit(String username, String password) {
            open("/client/login");
            field("Username").sendKeys(username);
            field("Password").sendKeys(password);
            clickButton("Login");
        }
    }

    @When("the guest chooses Continue as Guest")
    public void continueAsGuest() {
        waitFor(ctx.driver).until(ExpectedConditions.elementToBeClickable(By.xpath(
                "//*[self::a or self::button][contains(normalize-space(),'Continue as Guest')]"))).click();
    }

    @Then("the plant catalogue should open")
    public void catalogue() { waitFor(ctx.driver).until(ExpectedConditions.urlContains("/plants")); }

    @After("@restore-user")
    public void closeClientWindow() {
        if (clientWindow != null) clientWindow.quit();
    }
}
