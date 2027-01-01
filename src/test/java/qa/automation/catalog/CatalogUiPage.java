package qa.automation.catalog;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.Color;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import qa.automation.common.BasePage;
import qa.automation.common.Config;
import java.math.BigDecimal;
import java.util.List;

public class CatalogUiPage extends BasePage {
    private static final By CARDS = By.cssSelector(".plant-card");
    private static final By RESULT = By.cssSelector(".plant-card, [data-testid='catalog-empty']");

    public CatalogUiPage(WebDriver driver) { super(driver); }

    private WebElement byTestId(String testId) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("[data-testid='" + testId + "']")));
    }

    // waits until the element is visible and enabled, then clicks it
    private void click(WebElement element) { wait.until(ExpectedConditions.elementToBeClickable(element)).click(); }

    // ---- catalog ----

    public void openCatalog() {
        open("/client/plants");
        waitForResult();
    }

    private WebElement waitForResult() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(RESULT));
    }

    // the page replaces the cards without reloading, so wait until the old result is gone
    private void waitForNewResult(Runnable action) {
        WebElement oldResult = waitForResult();
        action.run();
        wait.until(ExpectedConditions.stalenessOf(oldResult));
        waitForResult();
    }

    public void search(String text) {
        WebElement box = byTestId("catalog-search");
        box.clear();
        box.sendKeys(text);
        waitForNewResult(() -> click(byTestId("catalog-search-button")));
    }

    public void filterByCategory(int categoryId) {
        Select filter = new Select(byTestId("catalog-category-filter"));
        waitForNewResult(() -> filter.selectByValue(String.valueOf(categoryId)));
    }

    public void sortBy(String option) {
        Select sort = new Select(byTestId("catalog-sort"));
        waitForNewResult(() -> sort.selectByVisibleText(option));
    }

    public List<WebElement> cards() { return driver.findElements(CARDS); }

    public WebElement card(int plantId) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".plant-card[data-id='" + plantId + "']")));
    }

    public WebElement badge(WebElement card) { return card.findElement(By.cssSelector(".stock-badge")); }

    public WebElement buyButton(WebElement card) { return card.findElement(By.cssSelector(".btn-buy")); }

    // the colour the user really sees, such as "#dc3545"
    public String backgroundColour(WebElement element) {
        return Color.fromString(element.getCssValue("background-color")).asHex();
    }

    public List<Integer> plantIds() {
        return cards().stream().map(card -> Integer.valueOf(card.getAttribute("data-id"))).toList();
    }

    public List<String> plantNames() { return cards().stream().map(card -> text(card, ".plant-name")).toList(); }

    public List<BigDecimal> prices() {
        return cards().stream().map(card -> new BigDecimal(text(card, ".plant-price").replace(",", ""))).toList();
    }

    // text of one part of a card, such as ".plant-price"
    public String text(WebElement card, String part) { return card.findElement(By.cssSelector(part)).getText(); }

    // ---- plant details ----

    public void openDetails(int plantId) { open("/client/plants/" + plantId); }

    public void clickPlantName(int plantId) { click(card(plantId).findElement(By.cssSelector(".plant-name"))); }

    public void clickBuy(int plantId) { click(buyButton(card(plantId))); }

    // one part of the details page, such as "plant-price"
    public WebElement detail(String testId) { return byTestId(testId); }

    public boolean detailsShown() {
        return driver.findElement(By.cssSelector("[data-testid='plant-details']")).isDisplayed();
    }

    // ---- client login ----

    public void openLogin() { open("/client/login"); }

    public void waitForLoginPage() { wait.until(ExpectedConditions.urlContains("/client/login")); }

    public void clientLogin() {
        byTestId("login-username").sendKeys(Config.CLIENT_USER);
        byTestId("login-password").sendKeys(Config.CLIENT_PASS);
        click(byTestId("login-submit"));
        wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("/client/login")));
    }

    // ---- buy plant ----

    public void openBuyPage(int plantId) {
        open("/client/plants/" + plantId + "/buy");
        byTestId("buy-plant-name");   // shown when the plant has loaded
    }

    public boolean onBuyPage(int plantId) {
        return driver.getCurrentUrl().endsWith("/client/plants/" + plantId + "/buy");
    }

    public void enterQuantity(int quantity) {
        WebElement box = byTestId("buy-quantity");
        box.clear();
        box.sendKeys(String.valueOf(quantity));
    }

    public void confirmPurchase() { click(byTestId("confirm-purchase")); }

    public String quantity() { return byTestId("buy-quantity").getAttribute("value"); }

    // one part of the buy page, such as "buy-total-price"
    public WebElement buyPart(String testId) { return byTestId(testId); }

    // ---- my purchases ----

    public void waitForPurchasesPage() { wait.until(ExpectedConditions.urlContains("/client/purchases")); }

    public WebElement purchaseRow(String plantName) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//tbody[@id='purchases-body']/tr[td[normalize-space()='" + plantName + "']]")));
    }
}
