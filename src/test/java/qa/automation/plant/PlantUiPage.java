package qa.automation.plant;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import qa.automation.common.BasePage;

public class PlantUiPage extends BasePage {

    public PlantUiPage(WebDriver driver) { super(driver); }

    private void type(WebElement element, String text) {
        element.clear();
        element.sendKeys(text);
    }

    public void addPlant(String name, String price, String qty) {
        open("/admin/plants/add");
        type(field("Plant Name"), name);
        new Select(field("Category")).selectByIndex(1);   // index 0 is "Select a category"
        type(field("Price"), price);
        type(field("Quantity"), qty);
        clickButton("Save");
    }

    public void search(String text) {
        open("/admin/plants");
        type(field("Search by name"), text);
        clickButton("Search");
    }

    public String rowText(String plantName) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//tr[td[normalize-space()='" + plantName + "']]"))).getText();
    }
}