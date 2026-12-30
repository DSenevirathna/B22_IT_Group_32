package qa.automation.category;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import qa.automation.common.BasePage;

public class CategoryUiPage extends BasePage {
    private static final By SUMMARY = testId("list-summary");
    private static final By PARENT_FILTER = testId("category-parent-filter");
    private static final By NOT_FOUND = testId("category-not-found");
    private static final By BACK_BUTTON = testId("back-to-categories");
    private static final By FORM = testId("category-form");
    private static final By CONFIRM_DIALOG = testId("confirm-dialog");
    private static final By CONFIRM_OK = testId("confirm-ok");
    private static final By ID_HEADER = By.cssSelector("#categories-table th[data-sort='id']");

    public CategoryUiPage(WebDriver driver) { super(driver); }

    private static By testId(String id) { return By.cssSelector("[data-testid='" + id + "']"); }

    private void type(WebElement element, String text) {
        element.clear();
        element.sendKeys(text);
    }

    // ---- Edit page ----

    public void openEdit(String id) { open("/admin/categories/edit/" + id); }

    public boolean notFoundIsShown() { return appears(NOT_FOUND); }

    public boolean backButtonIsShown() { return driver.findElement(BACK_BUTTON).isDisplayed(); }

    public boolean formIsShown() { return driver.findElement(FORM).isDisplayed(); }

    // ---- List page ----

    public void openList() {
        open("/admin/categories");
        // the first load has finished when "Loading..." is replaced
        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.xpath("//tbody[@id='categories-body']//td[starts-with(normalize-space(),'Loading')]")));
    }

    public void search(String text) {
        type(field("Search by name"), text);
        clickButton("Search");
    }

    // names are unique, so the search is finished when exactly one row is left
    public void searchOne(String name) {
        search(name);
        waitForSummary("Showing 1 of 1 category");
        wait.until(ExpectedConditions.visibilityOfElementLocated(row(name)));
    }

    public void clearSearchBox() { field("Search by name").clear(); }

    public String searchBoxText() { return field("Search by name").getDomProperty("value"); }

    public void reset() { clickButton("Reset"); }

    public void sortByName() {
        driver.findElement(By.cssSelector("#categories-table th[data-sort='name'] button")).click();
    }

    public void waitForSummary(String text) {
        wait.until(ExpectedConditions.textToBe(SUMMARY, text));
    }

    public String idSortDirection() { return driver.findElement(ID_HEADER).getDomAttribute("aria-sort"); }

    private By row(String name) {
        return By.xpath("//tbody[@id='categories-body']/tr[td[@class='category-name' and normalize-space()='" + name + "']]");
    }

    // ---- Parent filter ----

    private By filterOption(String name) {
        return By.xpath("//select[@id='parentId']/option[normalize-space()='" + name + "']");
    }

    public boolean parentFilterLists(String name) {
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(filterOption(name)));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    // waits, so a page that refreshes the filter shortly after the delete still passes
    public boolean parentFilterDropped(String name) {
        try {
            wait.until(ExpectedConditions.numberOfElementsToBe(filterOption(name), 0));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public String selectedParent() {
        return new Select(driver.findElement(PARENT_FILTER)).getFirstSelectedOption().getText();
    }

    // ---- Delete dialog ----

    private void openDeleteDialog(String name) {
        searchOne(name);
        driver.findElement(row(name)).findElement(By.cssSelector(".btn-delete")).click();
        // Bootstrap ignores clicks during the opening animation; it moves the focus to the dialog when done
        wait.until(d -> "confirm-dialog".equals(d.switchTo().activeElement().getDomAttribute("id")));
    }

    public void delete(String name) {
        openDeleteDialog(name);
        driver.findElement(CONFIRM_OK).click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(CONFIRM_DIALOG));
    }

    private boolean appears(By locator) {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }
}
