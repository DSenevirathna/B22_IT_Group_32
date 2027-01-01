package qa.automation.users;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import qa.automation.common.BasePage;
import java.text.Collator;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Predicate;

public class UsersListPage extends BasePage {
    private static final By ROWS = By.xpath("//table//tbody/tr[td[5]]");

    public UsersListPage(WebDriver driver) { super(driver); }

    // each row as: username, full name, email, date, status
    public List<List<String>> rows() {
        return driver.findElements(ROWS).stream()
                .map(r -> r.findElements(By.tagName("td")).stream().map(WebElement::getText).toList())
                .toList();
    }

    // waits for the table to reload into the expected state
    public boolean becomes(Predicate<List<List<String>>> expected, int seconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(seconds))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> expected.test(rows()));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public void openList() {
        open("/admin/users");
        becomes(r -> !r.isEmpty(), 10);
    }

    public void search(String text) {
        WebElement box = field("Search by username");
        box.clear();
        box.sendKeys(text);
        clickButton("Search");
    }

    public Select statusFilter() { return new Select(field("Status")); }

    public void filter(String status) {
        statusFilter().selectByVisibleText(status);
        clickButton("Search");
    }

    public String pageText() { return driver.findElement(By.tagName("body")).getText(); }

    public String badgeColour(String status) {
        return driver.findElement(By.xpath("//table//tbody//td[5]//*[normalize-space()='" + status + "']"))
                .getCssValue("background-color");
    }

    public static boolean ordered(List<List<String>> rows, String column, String direction) {
        Collator names = Collator.getInstance(Locale.ENGLISH);
        names.setStrength(Collator.SECONDARY);
        DateTimeFormatter date = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);
        Comparator<List<String>> order = column.equals("Username")
                ? (a, b) -> names.compare(a.get(0), b.get(0))
                : Comparator.comparing(r -> LocalDate.parse(r.get(3), date));
        if (direction.equals("desc")) order = order.reversed();
        for (int i = 1; i < rows.size(); i++) {
            if (order.compare(rows.get(i - 1), rows.get(i)) > 0) return false;
        }
        return rows.size() > 1;
    }

    public void clickHeading(String column) {
        WebElement heading = driver.findElement(By.xpath("//th[contains(normalize-space(),'" + column + "')]"));
        List<WebElement> inner = heading.findElements(By.cssSelector("a, button"));
        (inner.isEmpty() ? heading : inner.get(0)).click();
    }
}
