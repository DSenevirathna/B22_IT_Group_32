package qa.automation.category;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import qa.automation.common.BasePage;
import java.util.List;
import java.util.Objects;

public class CategoryUiPage extends BasePage {
    private static final By SUMMARY = testId("list-summary");
    private static final By PARENT_FILTER = testId("category-parent-filter");
    private static final By NOT_FOUND = testId("category-not-found");
    private static final By BACK_BUTTON = testId("back-to-categories");
    private static final By FORM = testId("category-form");
    private static final By NAME = testId("category-name");
    private static final By NAME_ERROR = testId("category-name-error");
    private static final By FORM_PARENT = testId("category-parent");
    private static final By SAVE = testId("category-save");
    private static final By ADD_BUTTON = testId("add-category");
    private static final By NAME_CELLS = By.cssSelector("#categories-body td.category-name");
    private static final By PARENT_CELLS = By.cssSelector("#categories-body td.category-parent");
    private static final By CONFIRM_DIALOG = testId("confirm-dialog");
    private static final By CONFIRM_OK = testId("confirm-ok");

    public CategoryUiPage(WebDriver driver) { super(driver); }

    private static By testId(String id) { return By.cssSelector("[data-testid='" + id + "']"); }

    private void click(By locator) { wait.until(ExpectedConditions.elementToBeClickable(locator)).click(); }

    private void clickInRow(String name, String button) {
        wait.until(ExpectedConditions.elementToBeClickable(
                driver.findElement(row(name)).findElement(By.cssSelector(button)))).click();
    }

    private void type(WebElement element, String text) {
        element.clear();
        element.sendKeys(text);
    }

    // ---- Add and Edit form ----

    // the form is hidden until the page has loaded the parents (and, on Edit, the category)
    public void waitForForm() { wait.until(ExpectedConditions.visibilityOfElementLocated(FORM)); }

    public void openAdd() {
        open("/admin/categories/add");
        waitForForm();
    }

    public void enterName(String name) { type(driver.findElement(NAME), name); }

    public String nameFieldText() { return driver.findElement(NAME).getDomProperty("value"); }

    // null selects "None (main category)"
    public void selectFormParent(Integer id) { formParents().selectByValue(id == null ? "" : id.toString()); }

    public List<String> formParentIds() {
        return formParents().getOptions().stream().map(o -> o.getDomProperty("value")).toList();
    }

    private Select formParents() { return new Select(driver.findElement(FORM_PARENT)); }

    public void save() { click(SAVE); }

    public String nameError() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(NAME_ERROR)).getText();
    }

    public boolean nameErrorIsBelowField() {
        return driver.findElement(NAME_ERROR).getLocation().y > driver.findElement(NAME).getLocation().y;
    }

    public void waitForPath(String path) {
        wait.until(d -> java.net.URI.create(d.getCurrentUrl()).getPath().equals(path));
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

    // Column is id, name or parent; direction is ascending or descending.
    // The first click on a column sorts it ascending and the next click reverses it.
    public void sortBy(String column, String direction) {
        By header = header(column);
        for (int clicks = 0; clicks < 2 && !direction.equals(sortDirection(column)); clicks++) {
            String before = sortDirection(column);
            click(By.cssSelector("#categories-table th[data-sort='" + column + "'] button"));
            wait.until(d -> !Objects.equals(before, d.findElement(header).getDomAttribute("aria-sort")));
        }
    }

    private static By header(String column) {
        return By.cssSelector("#categories-table th[data-sort='" + column + "']");
    }

    public void clickAdd() { click(ADD_BUTTON); }

    public void clickEdit(String name) {
        searchOne(name);
        clickInRow(name, ".btn-edit");
        waitForForm();
    }

    // Choosing a parent submits the filter by itself
    public void filterByParent(int id) {
        wait.until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector("[data-testid='category-parent-filter'] option[value='" + id + "']")));
        new Select(driver.findElement(PARENT_FILTER)).selectByValue(String.valueOf(id));
    }

    public List<String> names() { return texts(NAME_CELLS); }

    // waits until the column shows the expected texts; returns what it shows, for the failure message
    public List<String> waitForNames(List<String> expected) { return waitForTexts(NAME_CELLS, expected); }

    public List<String> waitForParents(List<String> expected) { return waitForTexts(PARENT_CELLS, expected); }

    private List<String> texts(By cells) {
        return driver.findElements(cells).stream().map(WebElement::getText).toList();
    }

    private List<String> waitForTexts(By cells, List<String> expected) {
        try {
            wait.ignoring(StaleElementReferenceException.class).until(d -> texts(cells).equals(expected));
            return expected;
        } catch (TimeoutException e) {
            return texts(cells);
        }
    }

    public boolean rowIsGone(String name) {
        try {
            return wait.until(ExpectedConditions.numberOfElementsToBe(row(name), 0)).isEmpty();
        } catch (TimeoutException e) {
            return false;
        }
    }

    public void waitForSummary(String text) {
        wait.until(ExpectedConditions.textToBe(SUMMARY, text));
    }

    public String sortDirection(String column) { return driver.findElement(header(column)).getDomAttribute("aria-sort"); }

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
        clickInRow(name, ".btn-delete");
        // Bootstrap ignores clicks during the opening animation; it moves the focus to the dialog when done
        wait.until(d -> "confirm-dialog".equals(d.switchTo().activeElement().getDomAttribute("id")));
    }

    public void delete(String name) {
        openDeleteDialog(name);
        click(CONFIRM_OK);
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
