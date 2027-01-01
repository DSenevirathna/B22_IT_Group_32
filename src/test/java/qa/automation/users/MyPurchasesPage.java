package qa.automation.users;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import qa.automation.common.BasePage;
import java.text.Collator;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class MyPurchasesPage extends BasePage {
    private static final By ROWS = By.xpath("//table//tbody/tr[td[5]]");

    public MyPurchasesPage(WebDriver driver) { super(driver); }

    public void signIn(String username, String password) {
        field("Username").sendKeys(username);
        field("Password").sendKeys(password);
        clickButton("Login");
    }

    public void openPurchases() {
        open("/client/purchases");
        wait.until(ExpectedConditions.visibilityOfElementLocated(ROWS));
    }

    // each row as: plant, quantity, unit price, total price, date
    public List<List<String>> rows() {
        return driver.findElements(ROWS).stream()
                .map(r -> r.findElements(By.tagName("td")).stream().map(WebElement::getText).toList())
                .toList();
    }

    public static double number(String text) { return Double.parseDouble(text.replaceAll("[^0-9.]", "")); }

    public boolean sorted(String column, String direction) {
        Collator names = Collator.getInstance(Locale.ENGLISH);
        names.setStrength(Collator.SECONDARY);
        DateTimeFormatter date = DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", Locale.ENGLISH);
        Comparator<List<String>> order;
        if (column.equals("Plant")) order = (a, b) -> names.compare(a.get(0), b.get(0));
        else if (column.equals("Quantity")) order = Comparator.comparingDouble(r -> number(r.get(1)));
        else if (column.equals("Total Price")) order = Comparator.comparingDouble(r -> number(r.get(3)));
        else order = Comparator.comparing(r -> LocalDateTime.parse(r.get(4), date));
        if (direction.equals("desc")) order = order.reversed();
        List<List<String>> rows = rows();
        for (int i = 1; i < rows.size(); i++) {
            if (order.compare(rows.get(i - 1), rows.get(i)) > 0) return false;
        }
        return rows.size() > 1;
    }

    public boolean becomesSorted(String column, String direction, int seconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(seconds))
                    .ignoring(StaleElementReferenceException.class)
                    .until(d -> sorted(column, direction));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public void clickHeading(String column) {
        WebElement heading = driver.findElement(By.xpath("//th[contains(normalize-space(),'" + column + "')]"));
        List<WebElement> inner = heading.findElements(By.cssSelector("a, button"));
        (inner.isEmpty() ? heading : inner.get(0)).click();
    }

    public void waitForPath(String path) { wait.until(ExpectedConditions.urlContains(path)); }

    // the row for one plant with the given quantity
    public List<String> row(String plant, int quantity) {
        return rows().stream()
                .filter(r -> r.get(0).equals(plant) && number(r.get(1)) == quantity)
                .findFirst().orElseThrow(() -> new AssertionError("No row for " + plant + ": " + rows()));
    }

    public int tableActions() {
        return driver.findElements(By.xpath("//table//tbody//button")).size();
    }
}
