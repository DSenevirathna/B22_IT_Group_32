package qa.automation.common;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import java.time.Duration;

public class BasePage {
    protected final WebDriver driver;
    protected final WebDriverWait wait;

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void open(String path) { driver.get(Config.BASE_URL + path); }

    // finds the input or select that follows a label such as "Price"
    protected WebElement field(String label) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(
            "//label[contains(normalize-space(),'" + label + "')]/following::*[self::input or self::select][1]")));
    }

    protected void clickButton(String text) {
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath(
            "//button[contains(normalize-space(),'" + text + "')]"))).click();
    }

    public void waitForText(String text) {
        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.tagName("body"), text));
    }

    public void adminLogin() {
        open("/admin/login");
        field("Username").sendKeys(Config.ADMIN_USER);
        field("Password").sendKeys(Config.ADMIN_PASS);
        clickButton("Login");
        wait.until(ExpectedConditions.urlContains("/admin/dashboard"));
    }
}