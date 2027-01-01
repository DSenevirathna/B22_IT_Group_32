package qa.automation.users;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import qa.automation.common.BasePage;
import java.time.Duration;

public class UsersUiPage extends BasePage {
    private static final By DIALOG = By.cssSelector("[data-testid='confirm-dialog']");

    public UsersUiPage(WebDriver driver) { super(driver); }

    private By row(String text) { return By.xpath("//tr[td[normalize-space()='" + text + "']]"); }

    private By statusCell(String username, String status) {
        return By.xpath("//tr[td[normalize-space()='" + username + "']]/td[normalize-space()='" + status + "']");
    }

    public void findUser(String username) {
        open("/admin/users");
        field("Search by username").sendKeys(username);
        clickButton("Search");
        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.tagName("body"), "Showing 1"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(row(username)));
    }

    public boolean isActive(String username) {
        return !driver.findElements(statusCell(username, "Active")).isEmpty();
    }

    public void deactivateThenCancel(String username) {
        driver.findElement(row(username))
                .findElement(By.xpath(".//button[contains(normalize-space(),'Deactivate')]")).click();
        // Bootstrap ignores clicks until the opening animation ends
        wait.until(d -> "confirm-dialog".equals(d.switchTo().activeElement().getDomAttribute("id")));
        driver.findElement(DIALOG)
                .findElement(By.xpath(".//button[normalize-space()='Cancel']")).click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(DIALOG));
    }

    // gives the page 3 seconds to (wrongly) change the status
    public boolean becomesInactive(String username) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(3))
                    .until(ExpectedConditions.presenceOfElementLocated(statusCell(username, "Inactive")));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public void clientLogin(String username, String password) {
        open("/client/login");
        field("Username").sendKeys(username);
        field("Password").sendKeys(password);
        clickButton("Login");
        waitForText("My Purchases");
    }

    public String purchaseRow(String plantName) {
        open("/client/purchases");
        return wait.until(ExpectedConditions.visibilityOfElementLocated(row(plantName))).getText();
    }
}
