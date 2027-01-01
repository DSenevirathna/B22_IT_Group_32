package qa.automation.sales;

import java.net.URI;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import qa.automation.common.BasePage;

public class SalesPages extends BasePage {
    private static final By PAGE_TITLE = By.cssSelector("[data-testid='page-title']");

    // Sell Plant page
    private static final By SELL_BUTTON = By.id("sell-button");

    // Sales list page
    private static final By SEARCH_BUTTON = By.cssSelector("[data-testid='sale-search-button']");
    private static final By EMPTY_LIST = By.cssSelector("[data-testid='sales-empty']");
    private static final By ROW_QUANTITY = By.cssSelector(".sale-quantity");
    private static final By ROW_TOTAL = By.cssSelector(".sale-total");
    private static final By ROW_CUSTOMER = By.cssSelector(".sale-customer");
    private static final By ROW_DELETE = By.cssSelector(".btn-delete");
    private static final By DIALOG = By.id("confirm-dialog");
    private static final By DIALOG_MESSAGE = By.cssSelector("[data-testid='confirm-message']");
    private static final By DIALOG_DELETE = By.cssSelector("[data-testid='confirm-ok']");

    // Dashboard page
    private static final By VIEW_USERS = By.cssSelector("[data-testid='dashboard-link-users']");

    public record SaleRow(String quantity, String totalPrice, String customer) { }

    public SalesPages(WebDriver driver) { super(driver); }

    // ---------- Sell Plant page ----------

    public void sellPlant(String plantName, int quantity) {
        open("/admin/sales/new");
        new Select(field("Plant")).selectByContainsVisibleText(plantName);   // "Name (Stock: 10)"
        submitSale(quantity);
    }

    public void sellWithoutPlant(int quantity) {
        open("/admin/sales/new");
        submitSale(quantity);
    }

    private void submitSale(int quantity) {
        field("Quantity").sendKeys(String.valueOf(quantity));
        click(SELL_BUTTON);
    }

    // ---------- Sales list page ----------

    // the list keeps its search in the address, so this shows only the sales of one plant
    public void openSalesOf(String plantName) { open("/admin/sales?search=" + plantName); }

    public SaleRow saleRow(String plantName) {
        WebElement row = findRow(plantName);
        return new SaleRow(row.findElement(ROW_QUANTITY).getText(),
                row.findElement(ROW_TOTAL).getText(),
                row.findElement(ROW_CUSTOMER).getText());
    }

    public void filterBySoldDate(String from, String to) {
        setDate("Sold from", from);
        setDate("Sold to", to);
        click(SEARCH_BUTTON);
    }

    public void chooseDelete(String plantName) { findRow(plantName).findElement(ROW_DELETE).click(); }

    public String deleteDialogMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(DIALOG_MESSAGE)).getText();
    }

    public void confirmDelete() {
        // the dialog ignores clicks while it slides in; it takes the focus once it is ready
        wait.until(d -> d.switchTo().activeElement().equals(d.findElement(DIALOG)));
        click(DIALOG_DELETE);
    }

    public String emptyListMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(EMPTY_LIST)).getText();
    }

    // CSS cannot match text, so a row is found by its plant name with XPath
    private WebElement findRow(String plantName) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//tbody[@id='sales-body']/tr[td[normalize-space()='" + plantName + "']]")));
    }

    // typing into a date field depends on the language of Chrome, so the value (yyyy-MM-dd) is set directly
    private void setDate(String label, String date) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].value = arguments[1]", field(label), date);
    }

    // ---------- Dashboard page ----------

    public void openUsersFromDashboard() {
        open("/admin/dashboard");
        click(VIEW_USERS);
        wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("/admin/dashboard")));
    }

    // ---------- all pages ----------

    // the message below a field has the id of the field plus "-error"
    public String errorBelow(String label) {
        By error = By.id(field(label).getDomAttribute("id") + "-error");
        return wait.until(ExpectedConditions.visibilityOfElementLocated(error)).getText();
    }

    public String pageTitle() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(PAGE_TITLE)).getText();
    }

    public String currentPath() { return URI.create(driver.getCurrentUrl()).getPath(); }

    private void click(By locator) { wait.until(ExpectedConditions.elementToBeClickable(locator)).click(); }
}
