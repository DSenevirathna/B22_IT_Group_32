package qa.automation.plant;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import qa.automation.common.BasePage;

import java.math.BigDecimal;
import java.net.URI;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PlantUiPage extends BasePage {
    record PlantDetails(int quantity, BigDecimal price, String category) {}
    record StockDetails(int quantity, boolean hasLowBadge) {}
    record PlantListPage(String summary, int rowCount, List<String> matchingNames) {}

    private static final String ADD_PATH = "/admin/plants/add";
    private static final String LIST_PATH = "/admin/plants";
    private static final String EMPTY_MESSAGE = "No plants found";
    private static final By TABLE_ROWS = By.cssSelector("table tbody tr");
    private static final By SECOND_PAGE = By.xpath(
            "//*[self::a or self::button][normalize-space(.)='2' or @aria-label='Page 2']");
    private static final String SUMMARY_TEXT = "starts-with(normalize-space(.),'Showing ') "
            + "and contains(normalize-space(.),' plants')";
    private static final By PAGE_SUMMARY = By.xpath("//*[" + SUMMARY_TEXT
            + " and not(*[" + SUMMARY_TEXT + "])]");
    private static final Pattern SUMMARY_RANGE = Pattern.compile(
            "Showing ([0-9]+)(?:\\s*[-–—]\\s*[0-9]+)? of [0-9]+ plants");
    private static final By STOCK_BADGES = By.cssSelector(".badge, .stock-badge, [data-testid='low-stock-badge']");
    private static final Pattern INTEGER = Pattern.compile("[0-9]+");
    private static final Pattern DECIMAL = Pattern.compile("[0-9]+(?:\\.[0-9]+)?");

    private static final By DIALOG = By.cssSelector(
            "#confirm-dialog, [role='dialog'], dialog[open], .modal.show, [data-testid='confirm-dialog']");

    private static final By DELETE = By.cssSelector(
            ".btn-delete, [aria-label='Delete'], [title='Delete'], [data-testid='plant-delete']");

    public PlantUiPage(WebDriver driver) {
        super(driver);
    }

    void addPlant(String name, PlantTestData.Category category, String price, String quantity) {
        open(ADD_PATH);
        enter(field("Plant Name"), name);
        selectCategory(category);
        enter(field("Price"), price);
        enter(field("Quantity"), quantity);
        clickButton("Save");
    }

    private void selectCategory(PlantTestData.Category category) {
        String value = Integer.toString(category.id());
        wait.until(browser -> {
            Select select = new Select(field("Category"));
            for (WebElement option : select.getOptions()) {
                if (!option.isEnabled()) {
                    continue;
                }
                if (value.equals(option.getDomProperty("value"))) {
                    select.selectByValue(value);
                    return true;
                }
                if (category.name().equals(option.getText().trim())) {
                    select.selectByVisibleText(option.getText());
                    return true;
                }
            }
            return false;
        });
    }

    private static void enter(WebElement input, String value) {
        input.clear();
        if (!value.isEmpty()) {
            input.sendKeys(value);
        }
    }

    public void waitForCreationMessage() {
        waitForText("Plant created successfully");
    }

    public void waitForFieldError(String label, String expectedMessage) {
        wait.withMessage("Expected validation for " + label + ": " + expectedMessage)
                .until(browser -> {
                    WebElement input = field(label);
                    String describedBy = input.getDomAttribute("aria-describedby");
                    if (describedBy != null) {
                        for (String id : describedBy.trim().split("\\s+")) {
                            if (!id.isEmpty() && showsMessage(driver.findElements(By.id(id)), expectedMessage)) {
                                return true;
                            }
                        }
                    }

                    String controlId = input.getDomAttribute("id");
                    if (controlId != null && showsMessage(driver.findElements(By.id(controlId + "Error")),
                            expectedMessage)) {
                        return true;
                    }

                    // A field wrapper may contain a label, the input and its own validation message.
                    List<WebElement> wrappers = input.findElements(By.xpath(
                            "./ancestor::*[not(self::form) and count(.//input | .//select | .//textarea) = 1]"));
                    return wrappers.stream().anyMatch(wrapper -> showsMessage(
                            wrapper.findElements(By.xpath(".//*[not(*)]")), expectedMessage));
                });
    }

    private static boolean showsMessage(List<WebElement> elements, String message) {
        return elements.stream().anyMatch(element -> element.isDisplayed()
                && message.equals(element.getText().trim()));
    }

    public void search(String query) {
        open(LIST_PATH);
        enter(field("Search by name"), query);
        clickButton("Search");
    }

    void openSecondPage() {
        wait.withMessage("Could not activate page 2 of the plant list")
                .until(ExpectedConditions.refreshed(browser -> {
                    WebElement control = ExpectedConditions.elementToBeClickable(SECOND_PAGE).apply(browser);
                    if (control == null) {
                        return false;
                    }
                    ((JavascriptExecutor) browser).executeScript(
                            "arguments[0].scrollIntoView({block: 'center', inline: 'nearest'});", control);
                    try {
                        control.click();
                    } catch (ElementClickInterceptedException intercepted) {
                        // A fixed footer can cover the pointer target. Activate the same control with Enter.
                        control.sendKeys(Keys.ENTER);
                    }
                    return true;
                }));
    }

    PlantListPage readListPage(int firstResult, Set<String> scenarioNames) {
        return wait.withMessage("Expected the plant list to show a page starting at result " + firstResult)
                .until(ExpectedConditions.refreshed(browser -> {
                    for (WebElement summaryElement : browser.findElements(PAGE_SUMMARY)) {
                        if (!summaryElement.isDisplayed()) {
                            continue;
                        }
                        String summary = summaryElement.getText().replace('\u00a0', ' ')
                                .replaceAll("\\s+", " ").trim();
                        Matcher range = SUMMARY_RANGE.matcher(summary);
                        if (range.matches() && Integer.parseInt(range.group(1)) == firstResult) {
                            return readVisibleRows(summary, scenarioNames);
                        }
                    }
                    return null;
                }));
    }

    private PlantListPage readVisibleRows(String summary, Set<String> scenarioNames) {
        List<List<String>> rows = driver.findElements(TABLE_ROWS).stream()
                .filter(WebElement::isDisplayed)
                .map(row -> row.findElements(By.tagName("td")))
                .filter(cells -> cells.size() > 1)
                .map(cells -> cells.stream().map(cell -> cell.getText().trim()).toList())
                .toList();
        List<String> names = rows.stream()
                .flatMap(row -> row.stream().filter(scenarioNames::contains).limit(1))
                .toList();
        return new PlantListPage(summary, rows.size(), names);
    }

    PlantDetails plantDetails(String name) {
        return readPlantRow(name, row -> new PlantDetails(quantity(row), price(row), category(row)));
    }

    StockDetails stockDetails(String name) {
        return readPlantRow(name, row -> new StockDetails(quantity(row),
                showsMessage(row.findElements(STOCK_BADGES), "Low")));
    }

    private <T> T readPlantRow(String name, Function<WebElement, T> readDetails) {
        return wait.withMessage("Expected a plant row with the exact name " + name)
                .until(ExpectedConditions.refreshed(browser -> browser.findElements(TABLE_ROWS).stream()
                        .filter(WebElement::isDisplayed)
                        .filter(row -> row.findElements(By.tagName("td")).stream()
                                .anyMatch(cell -> name.equals(cell.getText().trim())))
                        .findFirst().map(readDetails).orElse(null)));
    }

    public void waitForEmptyResults() {
        wait.withMessage("Expected the plants table to show an empty search result")
                .until(ExpectedConditions.refreshed(browser -> {
                    List<WebElement> rows = browser.findElements(TABLE_ROWS).stream()
                            .filter(WebElement::isDisplayed).toList();
                    if (rows.isEmpty()) {
                        return showsMessage(browser.findElements(By.xpath(
                                "//main//*[normalize-space()='No plants found']")), EMPTY_MESSAGE);
                    }
                    return rows.size() == 1 && EMPTY_MESSAGE.equals(rows.getFirst().getText().trim());
                }));
    }

    private int quantity(WebElement row) {
        String value = column(row, "quantity", "qty", "stock", "stock quantity");
        Matcher matcher = INTEGER.matcher(value.replace(",", ""));
        assertTrue(matcher.find(), () -> "No quantity displayed in '" + value + "'");
        return Integer.parseInt(matcher.group());
    }

    private String category(WebElement row) {
        return column(row, "category", "sub-category", "subcategory");
    }

    private BigDecimal price(WebElement row) {
        String value = column(row, "price", "unit price");
        Matcher number = DECIMAL.matcher(value.replace(",", ""));
        assertTrue(number.find(), () -> "No price displayed in '" + value + "'");
        return new BigDecimal(number.group());
    }

    private static String column(WebElement row, String... labels) {
        WebElement table = row.findElement(By.xpath("./ancestor::table[1]"));
        List<WebElement> headers = table.findElements(By.cssSelector("thead tr:last-child th"));
        List<WebElement> cells = row.findElements(By.xpath("./td"));
        String result = null;
        for (int index = 0; index < Math.min(headers.size(), cells.size()); index++) {
            String header = headers.get(index).getText().trim().toLowerCase(Locale.ROOT);
            if (Arrays.asList(labels).contains(header)) {
                result = cells.get(index).getText().trim();
                break;
            }
        }
        assertNotNull(result, () -> "Expected a plant table column labeled " + Arrays.toString(labels));
        return result;
    }

    void openAddForm() {
        open(ADD_PATH);
    }

    void openEditPage(String id) {
        open(LIST_PATH + "/edit/" + id);
    }

    void openPlantEdit(String name, int id) {
        search(name);
        WebElement link = readPlantRow(name, row -> row.findElements(
                        By.cssSelector("a[href*='/admin/plants/edit/" + id + "']")).stream()
                .findFirst().orElse(null));
        click(link);
        wait.until(ExpectedConditions.urlContains(LIST_PATH + "/edit/" + id));
    }

    void changeField(String label, String value) {
        enter(field(label), value);
    }

    String fieldValue(String label) {
        return field(label).getDomProperty("value");
    }

    void saveForm() {
        clickButton("Save");
    }

    void waitForListRoute() {
        wait.until(browser -> LIST_PATH.equals(URI.create(browser.getCurrentUrl()).getPath()));
    }

    void waitForLabel(String text) {
        waitForText(text);
    }

    boolean hasBackToPlants() {
        return visibleElements(By.xpath("//*[self::a or self::button][normalize-space(.)='Back to Plants']"))
                .stream().findAny().isPresent();
    }

    boolean hasPlantEditor() {
        return !visibleElements(By.xpath("//label[contains(normalize-space(.),'Plant Name')]")).isEmpty();
    }

    String categoryPlaceholder() {
        return new Select(field("Category")).getOptions().getFirst().getText().trim();
    }

    String parentGroupFor(PlantTestData.Category subcategory) {
        By option = By.cssSelector("option[value='" + subcategory.id() + "']");
        return wait.until(ExpectedConditions.refreshed(browser -> {
            for (WebElement child : field("Category").findElements(option)) {
                List<WebElement> groups = child.findElements(By.xpath("./parent::optgroup"));
                if (!groups.isEmpty()) {
                    return groups.getFirst().getDomAttribute("label");
                }
            }
            return null;
        }));
    }

    boolean canSelectCategory(int id) {
        return new Select(field("Category")).getOptions().stream()
                .anyMatch(option -> option.isEnabled() && Integer.toString(id).equals(option.getDomProperty("value")));
    }

    void chooseDelete(String plantName) {
        search(plantName);
        WebElement delete = readPlantRow(plantName, row -> row.findElements(DELETE).stream()
                .filter(WebElement::isDisplayed).findFirst()
                .orElseGet(() -> row.findElements(By.xpath(".//button[normalize-space(.)='Delete']")).stream()
                        .filter(WebElement::isDisplayed).findFirst().orElse(null)));
        click(delete);
    }

    String deleteDialogMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(DIALOG)).getText();
    }

    boolean hasDeleteDialogAction(String action) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(DIALOG))
                .findElements(action(action)).stream().anyMatch(WebElement::isDisplayed);
    }

    void chooseDeleteDialogAction(String choice) {
        WebElement dialog = wait.until(ExpectedConditions.visibilityOfElementLocated(DIALOG));
        click(dialog.findElement(action(choice)));
    }

    void waitForPlantRow(String name) {
        readPlantRow(name, row -> row.getText());
    }

    private void click(WebElement element) {
        WebElement ready = wait.until(ExpectedConditions.elementToBeClickable(element));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", ready);
        try {
            ready.click();
        } catch (ElementClickInterceptedException intercepted) {
            ready.sendKeys(Keys.ENTER);
        }
    }

    private static By action(String label) {
        return By.xpath(".//*[self::a or self::button][normalize-space(.)='" + label + "']");
    }

    private List<WebElement> visibleElements(By selector) {
        return driver.findElements(selector).stream().filter(WebElement::isDisplayed).toList();
    }
}