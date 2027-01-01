package qa.automation.sales;

import java.net.URI;
import java.util.List;
import java.util.Map;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chromium.HasCdp;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import qa.automation.common.BasePage;

public class SalesPages extends BasePage {
    private static final By PAGE_TITLE = By.cssSelector("[data-testid='page-title']");
    private static final By APP_NAME = By.cssSelector(".navbar-brand");

    // Sell Plant page
    private static final By SELL_BUTTON = By.id("sell-button");
    private static final By SALE_SUMMARY = By.id("sale-summary");
    private static final By BREADCRUMB_LINK = By.cssSelector(".breadcrumb a");

    // Sales list page
    private static final By SELL_PLANT_LINK = By.cssSelector("[data-testid='sell-plant']");
    private static final By SEARCH_BUTTON = By.cssSelector("[data-testid='sale-search-button']");
    private static final By LIST_BODY = By.id("sales-body");
    private static final By LIST_SUMMARY = By.id("list-summary");
    private static final By EMPTY_LIST = By.cssSelector("[data-testid='sales-empty']");
    private static final By ALERT_TEXT = By.cssSelector("#page-alert .alert-text");
    private static final By ROWS = By.cssSelector("#sales-body tr[data-id]");
    private static final By ROW_PLANTS = By.cssSelector("#sales-body .sale-plant");
    private static final By ROW_QUANTITY = By.cssSelector(".sale-quantity");
    private static final By ROW_TOTAL = By.cssSelector(".sale-total");
    private static final By ROW_DATE = By.cssSelector(".sale-date");
    private static final By ROW_CUSTOMER = By.cssSelector(".sale-customer");
    private static final By ROW_DELETE = By.cssSelector(".btn-delete");
    private static final By DIALOG = By.id("confirm-dialog");
    private static final By DIALOG_MESSAGE = By.cssSelector("[data-testid='confirm-message']");
    private static final By DIALOG_BUTTONS = By.cssSelector("#confirm-dialog .modal-footer button");
    private static final By DIALOG_DELETE = By.cssSelector("[data-testid='confirm-ok']");

    public record SaleRow(String quantity, String totalPrice, String customer) { }

    public SalesPages(WebDriver driver) { super(driver); }

    // ---------- Sell Plant page ----------

    public void openSellPage() { open("/admin/sales/new"); }

    public void openSellPageFromList() {
        open("/admin/sales");
        click(SELL_PLANT_LINK);
        wait.until(ExpectedConditions.urlContains("/admin/sales/new"));
    }

    // lets the page receive only this plant from the app, as if no other plant existed
    public void receiveOnlyPlant(String plantName) {
        String script = """
                const realFetch = window.fetch;
                window.fetch = async (url, options) => {
                  const response = await realFetch(url, options);
                  if (!String(url).includes('/api/admin/plants/in-stock')) return response;
                  const body = await response.json();
                  body.data = body.data.filter((plant) => plant.name === '%s');
                  return new Response(JSON.stringify(body), { status: response.status });
                };""".formatted(plantName);
        ((HasCdp) driver).executeCdpCommand("Page.addScriptToEvaluateOnNewDocument", Map.of("source", script));
    }

    public void enterSale(String plantName, int quantity) {
        openSellPage();
        new Select(field("Plant")).selectByContainsVisibleText(plantName);   // "Name (Stock: 10)"
        field("Quantity").sendKeys(String.valueOf(quantity));
    }

    public void sellPlant(String plantName, int quantity) {
        enterSale(plantName, quantity);
        click(SELL_BUTTON);
    }

    public void sellWithoutPlant(int quantity) {
        openSellPage();
        field("Quantity").sendKeys(String.valueOf(quantity));
        click(SELL_BUTTON);
    }

    public String selectedPlant() { return new Select(field("Plant")).getFirstSelectedOption().getText(); }

    // every option except the first one, "Select a plant"
    public List<String> plantOptions() {
        return new Select(field("Plant")).getOptions().stream().skip(1).map(WebElement::getText).toList();
    }

    public String quantity() { return field("Quantity").getDomProperty("value"); }

    public String saleSummary() { return textOf(SALE_SUMMARY); }

    public String breadcrumbText() { return textOf(BREADCRUMB_LINK); }

    public String breadcrumbPath() { return driver.findElement(BREADCRUMB_LINK).getDomAttribute("href"); }

    // ---------- Sales list page ----------

    public void openSalesList() {
        open("/admin/sales");
        waitForList();
    }

    // the list keeps its search in the address, so this shows only the sales that match the text
    public void openSalesOf(String text) {
        open("/admin/sales?search=" + text);
        waitForList();
    }

    public void openSalesOf(String text, String pageSize) {
        open("/admin/sales?search=" + text + "&size=" + pageSize);
        waitForList();
    }

    public void search(String text) {
        field("Search plant or customer").sendKeys(text);
        click(SEARCH_BUTTON);
    }

    public void chooseCustomerType(String type) { new Select(field("Customer type")).selectByVisibleText(type); }

    public void filterBySoldDate(String from, String to) {
        setDate("Sold from", from);
        setDate("Sold to", to);
        click(SEARCH_BUTTON);
    }

    public SaleRow saleRow(String plantName) {
        WebElement row = findRow(plantName);
        return new SaleRow(row.findElement(ROW_QUANTITY).getText(),
                row.findElement(ROW_TOTAL).getText(),
                row.findElement(ROW_CUSTOMER).getText());
    }

    public String soldDate(String plantName) { return findRow(plantName).findElement(ROW_DATE).getText(); }

    public void waitUntilNotListed(String plantName) {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(rowOf(plantName)));
    }

    public List<String> listedPlants() {
        return driver.findElements(ROW_PLANTS).stream().map(WebElement::getText).toList();
    }

    public int rowCount() { return driver.findElements(ROWS).size(); }

    public String listSummary() { return driver.findElement(LIST_SUMMARY).getText(); }

    // empty when the page shows no message
    public String alertText() {
        return driver.findElements(ALERT_TEXT).stream().map(WebElement::getText).findFirst().orElse("");
    }

    public String emptyListMessage() { return textOf(EMPTY_LIST); }

    public void chooseDelete(String plantName) { findRow(plantName).findElement(ROW_DELETE).click(); }

    public String deleteDialogMessage() { return textOf(DIALOG_MESSAGE); }

    public List<String> deleteDialogButtons() {
        return driver.findElements(DIALOG_BUTTONS).stream().map(WebElement::getText).toList();
    }

    public void confirmDelete() {
        // the dialog ignores clicks while it slides in; it takes the focus once it is ready
        wait.until(d -> d.switchTo().activeElement().equals(d.findElement(DIALOG)));
        click(DIALOG_DELETE);
    }

    private void waitForList() {
        wait.until(d -> {
            String text = d.findElement(LIST_BODY).getText();
            return !text.isEmpty() && !text.startsWith("Loading");
        });
    }

    // CSS cannot match text, so a row is found by its plant name with XPath
    private static By rowOf(String plantName) {
        return By.xpath("//tbody[@id='sales-body']/tr[td[normalize-space()='" + plantName + "']]");
    }

    private WebElement findRow(String plantName) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(rowOf(plantName)));
    }

    // typing into a date field depends on the language of Chrome, so the value (yyyy-MM-dd) is set directly
    private void setDate(String label, String date) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].value = arguments[1]", field(label), date);
    }

    // ---------- Dashboard page ----------

    public void openDashboard() { open("/admin/dashboard"); }

    // value is the end of the data-testid, such as total-sales
    public String dashboardValue(String value) {
        By locator = By.cssSelector("[data-testid='dashboard-" + value + "']");
        wait.until(ExpectedConditions.not(ExpectedConditions.textToBe(locator, "…")));   // still loading
        return textOf(locator);
    }

    public void followDashboardLink(String card) {
        openDashboard();
        click(By.cssSelector("[data-testid='dashboard-link-" + card + "']"));
        wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("/admin/dashboard")));
    }

    // ---------- all pages ----------

    public String appName() { return textOf(APP_NAME); }

    public String pageTitle() { return textOf(PAGE_TITLE); }

    public String currentPath() { return URI.create(driver.getCurrentUrl()).getPath(); }

    // the message below a field has the id of the field plus "-error"
    public String errorBelow(String label) { return textOf(By.id(field(label).getDomAttribute("id") + "-error")); }

    private String textOf(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator)).getText();
    }

    private void click(By locator) { wait.until(ExpectedConditions.elementToBeClickable(locator)).click(); }
}
