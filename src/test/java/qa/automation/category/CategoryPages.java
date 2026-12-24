package qa.automation.category;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import qa.automation.common.BasePage;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Page Object for the Admin App category pages (SRS 6.3):
 * the Category List page (/admin/categories) and the Add / Edit Category page.
 * All locators for these pages live here, not in the steps.
 */
public class CategoryPages extends BasePage {

    // ---------- locators ----------
    private static final By SEARCH_BOX = By.xpath(
            "//input[@type='search' or contains(translate(@placeholder,'SEARCH','search'),'search')"
            + " or contains(translate(@aria-label,'SEARCH','search'),'search')]");
    private static final By PARENT_FILTER = By.xpath("//select[option[normalize-space()='All']]");
    private static final By TABLE_ROWS = By.xpath("//table//tbody/tr[count(td) >= 3]");
    private static final By ADD_CATEGORY = By.xpath(
            "//*[self::a or self::button][contains(normalize-space(),'Add Category')]");
    // the confirmation dialog (id="confirm-dialog"), only once it is shown
    private static final By DIALOG_DELETE = By.xpath(
            "//*[@id='confirm-dialog' and contains(concat(' ', @class, ' '), ' show ')]"
            + "//button[normalize-space()='Delete']");

    // column positions on the list page: ID, Name, Parent, Actions
    private static final int ID_COL = 1, NAME_COL = 2, PARENT_COL = 3;

    public CategoryPages(WebDriver driver) {
        super(driver);
        // the list is redrawn after search, filter and sort; re-read it instead of failing
        wait.ignoring(StaleElementReferenceException.class);
    }

    // ---------- Category List page ----------

    public void openList() {
        open("/admin/categories");
        waitForListToLoad();
    }

    /** The table has rows, or the empty-list message is shown. */
    private void waitForListToLoad() {
        wait.until(d -> !d.findElements(TABLE_ROWS).isEmpty()
                || d.findElement(By.tagName("body")).getText().contains("No category found"));
    }

    public void search(String text) {
        WebElement box = wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_BOX));
        box.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
        box.sendKeys(text, Keys.ENTER);
    }

    public void selectParentFilter(String mainCategoryName) {
        WebElement select = wait.until(ExpectedConditions.visibilityOfElementLocated(PARENT_FILTER));
        new Select(select).selectByVisibleText(mainCategoryName);
    }

    public void clickColumnHeader(String column) {
        By header = By.xpath("//table//th[contains(normalize-space(),'" + column + "')]");
        WebElement th = wait.until(ExpectedConditions.visibilityOfElementLocated(header));
        List<WebElement> inner = th.findElements(By.xpath(".//button | .//a"));
        (inner.isEmpty() ? th : inner.get(0)).click();
    }

    public List<String> rowNames() { return column(NAME_COL); }
    public List<String> rowParents() { return column(PARENT_COL); }
    public List<String> rowIds() { return column(ID_COL); }

    private List<String> column(int col) {
        List<String> values = new ArrayList<>();
        for (WebElement row : driver.findElements(TABLE_ROWS)) {
            values.add(row.findElement(By.xpath("./td[" + col + "]")).getText().trim());
        }
        return values;
    }

    /** Waits for the list to refresh, then fails with the actual values if it never matches. */
    public void waitForRowNames(List<String> expected) {
        waitUntilEquals(expected, this::rowNames);
    }

    /** Same as waitForRowNames, but the order of the rows does not matter. */
    public void waitForRowNamesInAnyOrder(List<String> expected) {
        List<String> sorted = expected.stream().sorted().toList();
        waitUntilEquals(sorted, () -> rowNames().stream().sorted().toList());
    }

    /** Waits until every row name contains the text (ignoring case), or the list is empty. */
    public void waitForRowsMatching(String text) {
        String lower = text.toLowerCase();
        try {
            wait.until(d -> rowNames().stream().allMatch(n -> n.toLowerCase().contains(lower)));
        } catch (TimeoutException ignored) {
            // the caller's assertion reports what is shown
        }
    }

    public void clickRowAction(String categoryName, String action) {
        By button = By.xpath("//table//tbody/tr[td[" + NAME_COL + "][normalize-space()='" + categoryName + "']]"
                + "//*[self::a or self::button][contains(normalize-space(),'" + action + "')]");
        wait.until(ExpectedConditions.elementToBeClickable(button)).click();
    }

    /** Confirms the delete dialog (SRS 2.4: a dialog with Cancel and Delete buttons). */
    public void confirmDelete() {
        wait.until(ExpectedConditions.elementToBeClickable(DIALOG_DELETE)).click();
    }

    public void clickAddCategory() {
        wait.until(ExpectedConditions.elementToBeClickable(ADD_CATEGORY)).click();
    }

    // ---------- Add / Edit Category page ----------

    public void openAddPage() { open("/admin/categories/add"); }

    public void openEditPage(long id) { open("/admin/categories/edit/" + id); }

    public void enterCategoryName(String name) {
        WebElement input = field("Category Name");
        input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
        input.sendKeys(name);
    }

    public void save() { clickButton("Save"); }

    public List<String> parentDropdownOptions() {
        Select select = new Select(field("Parent Category"));
        wait.until(d -> select.getOptions().size() > 1);
        return select.getOptions().stream().map(o -> o.getText().trim()).toList();
    }

    public void waitForUrl(String path) {
        try {
            wait.until(d -> isOn(path));
        } catch (TimeoutException e) {
            assertEquals(path, driver.getCurrentUrl(), "Browser did not reach " + path);
        }
    }

    /** True when the address ends with the path (ignoring a query string). */
    public boolean isOn(String path) {
        String url = driver.getCurrentUrl().split("\\?")[0];
        return url.endsWith(path);
    }

    // ---------- helpers ----------

    private <T> void waitUntilEquals(T expected, Supplier<T> actual) {
        try {
            wait.until(d -> expected.equals(actual.get()));
        } catch (TimeoutException e) {
            assertEquals(expected, actual.get());
        }
    }
}
