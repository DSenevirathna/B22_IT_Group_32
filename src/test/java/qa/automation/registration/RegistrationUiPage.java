package qa.automation.registration;

import java.util.List;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import qa.automation.common.BasePage;

// Page Object for the Client registration page
public class RegistrationUiPage extends BasePage {
    // field label on the page
    private static final Map<String, String> FIELD_TEST_IDS = Map.of(
            "Full Name", "full-name",
            "Email", "email",
            "Username", "username",
            "Password", "password",
            "Confirm Password", "confirm-password");
    private static final Map<String, String> FIELD_IDS = Map.of(
            "Full Name", "fullName",
            "Email", "email",
            "Username", "username",
            "Password", "password",
            "Confirm Password", "confirmPassword");

    public RegistrationUiPage(WebDriver driver) { super(driver); }

    private static By testId(String id) {
        return By.cssSelector("[data-testid='" + id + "']");
    }

    private WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    private void click(By locator) {
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center', behavior: 'instant'});", element);
        wait.until(ExpectedConditions.elementToBeClickable(element)).click();
    }

    private boolean isShown(By locator) {
        return driver.findElements(locator).stream().anyMatch(WebElement::isDisplayed);
    }

    private static String fieldTestId(String label) {
        String id = FIELD_TEST_IDS.get(label);
        if (id == null) throw new IllegalArgumentException("Unknown registration field: " + label);
        return id;
    }

    // registration page
    public void openRegistration() {
        open("/client/register");
        visible(testId("register-form"));
    }

    public String title() {
        return visible(testId("register-title")).getText().trim();
    }

    // the label of the field ends with the red "*" (mandotory marker)
    public boolean isMarkedMandatory(String label) {
        By marker = By.cssSelector("label[for='" + FIELD_IDS.get(label) + "'] span.text-danger");
        return isShown(marker) && driver.findElement(marker).getText().trim().equals("*");
    }

    public String inputType(String label) {
                return visible(testId("register-" + fieldTestId(label))).getDomAttribute("type");
    }

    public void type(String label, String value) {
        WebElement input = visible(testId("register-" + fieldTestId(label)));
        input.clear();
        input.sendKeys(value);
    }

    public void fill(String fullName, String email, String username, String password, String confirmPassword) {
        type("Full Name", fullName);
        type("Email", email);
        type("Username", username);
        type("Password", password);
        type("Confirm Password", confirmPassword);
    }

        public void submit() {
        click(testId("register-submit"));
    }

    public String errorFor(String label) {
        return visible(testId("register-" + fieldTestId(label) + "-error")).getText().trim();
    }

    public boolean isOnRegistrationPage() {
        return driver.getCurrentUrl().contains("/client/register") && isShown(testId("register-form"));
    }

    // where the browser ends up
    public void waitForPath(String path) {
        wait.until(ExpectedConditions.urlContains(path));
    }

    // the message passed from the registration page, shown at the top of the login card
    public String loginCardMessage() {
        waitForPath("/client/login");
        WebElement alert = visible(testId("login-alert"));
        wait.until(d -> !alert.getText().isBlank());
        return alert.getText().trim();
    }

    // Client App header
    public boolean headerShows(String item) {
        visible(testId("header-plants"));   
        return isShown(headerLocator(item));
    }

    private By headerLocator(String item) {
        switch (item) {
            case "Login": return testId("header-login");
            case "Register": return testId("header-register");
            case "My Purchases": return testId("header-my-purchases");
            case "Logout": return testId("header-logout");
            case "username": return testId("header-username");
            default: throw new IllegalArgumentException("Unknown header item: " + item);
        }
    }

    
    // Client login (setup for the logged-in Client scenario)
    public void clientLogin(String username, String password) {
        open("/client/login");
        visible(testId("login-username")).sendKeys(username);
        visible(testId("login-password")).sendKeys(password);
        click(testId("login-submit"));
        visible(testId("header-username"));
    }

    // Admin Users list
 public Map<String, String> adminUserRow(String username) {
        open("/admin/users");
        WebElement search = visible(testId("user-search"));
        search.clear();
        search.sendKeys(username);
        click(testId("user-search-button"));
        By row = By.xpath("//td[contains(@class,'user-username')][normalize-space()='" + username + "']/ancestor::tr");
        return wait.ignoring(StaleElementReferenceException.class).until(d -> {
            List<WebElement> rows = d.findElements(row);
            if (rows.size() != 1) return null;
            WebElement r = rows.get(0);
            return Map.of(
                    "fullName", cellText(r, "user-fullname"),
                    "email", cellText(r, "user-email"),
                    "status", cellText(r, "user-status"));
        });
    }

    private static String cellText(WebElement row, String cellClass) {
        return row.findElement(By.cssSelector("td." + cellClass)).getText().trim();
    }
}