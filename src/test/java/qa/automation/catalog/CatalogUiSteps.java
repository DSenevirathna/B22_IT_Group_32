package qa.automation.catalog;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import qa.automation.common.TestContext;
import qa.automation.common.TestData;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CatalogUiSteps {
    private final TestContext ctx;
    private final CatalogTestData data;
    private String categoryPath;
    private static final Map<String, String> BADGE_COLOURS =
            Map.of("red", "#dc3545", "orange", "#fd7e14", "green", "#198754");

    public CatalogUiSteps(TestContext ctx, CatalogTestData data) {
        this.ctx = ctx;
        this.data = data;
    }

    private CatalogUiPage pages() { return new CatalogUiPage(ctx.driver); }

    // ---- test data ----

    @Given("a Boston Fern and a Peace Lily exist in the catalog")
    public void fernAndLilyExist() {
        int subId = data.createSubCategory(data.createMainCategory());
        ctx.itemName = TestData.unique("Boston Fern ");
        data.createPlant(subId, ctx.itemName, "18.5", "10");
        data.createPlant(subId, TestData.unique("Peace Lily "), "18.5", "10");
    }

    @Given("plants with prices {string}, {string} and {string} exist in the catalog")
    public void plantsWithPrices(String first, String second, String third) {
        int subId = data.createSubCategory(data.createMainCategory());
        for (String price : List.of(first, second, third)) {
            data.createPlant(subId, TestData.unique("Price "), price, "10");
        }
    }

    @Given("a plant with price {string} and stock {int} exists in a known catalog category")
    public void plantInKnownCategory(String price, int stock) {
        String main = TestData.unique("O");
        String sub = TestData.unique("F");
        categoryPath = main + " > " + sub;
        int subId = data.createSubCategory(data.createMainCategory(main), sub);
        ctx.itemName = TestData.unique("Details ");
        data.plantId = data.createPlant(subId, ctx.itemName, price, String.valueOf(stock));
    }

    // ---- actions ----

    @When("I open the Plant Catalog page")
    public void openCatalog() { pages().openCatalog(); }

    @When("I search the catalog page for {string}")
    public void search(String text) { pages().search(text); }

    @When("I filter the catalog page by the first main category")
    public void filterByMainCategory() { pages().filterByCategory(data.mainCategoryId); }

    @When("I sort the catalog page by {string}")
    public void sortBy(String option) { pages().sortBy(option); }

    @When("I search the catalog page for that plant")
    public void searchThatPlant() { pages().search(ctx.itemName); }

    @When("I click the name of that plant on the catalog page")
    public void clickPlantName() { pages().clickPlantName(data.plantId); }

    @When("I open the catalog details page of the plant with id {int}")
    public void openDetails(int id) { pages().openDetails(id); }

    @Given("I am logged in to the Client App to buy from the catalog")
    public void clientLogin() {
        pages().openLogin();
        pages().clientLogin();
    }

    @When("I click Buy for that plant on the catalog page")
    public void clickBuy() { pages().buyButton(pages().card(data.plantId)).click(); }

    @When("I log in as a Client on the login page opened by the catalog")
    public void loginAfterBuy() { pages().clientLogin(); }

    @When("I open the buy page of that catalog plant")
    public void openBuyPage() { pages().openBuyPage(data.plantId); }

    @When("I enter the quantity {int} on the catalog buy page")
    public void enterQuantity(int quantity) { pages().enterQuantity(quantity); }

    @When("I confirm the purchase on the catalog buy page")
    public void confirmPurchase() { pages().buyPart("confirm-purchase").click(); }

    // ---- checks ----

    @Then("the catalog page should show {int} plants")
    public void plantCount(int count) { assertEquals(count, pages().cards().size(), "Wrong number of plants"); }

    @Then("the plants on the catalog page should be in A-Z order by name")
    public void sortedByName() {
        List<String> names = pages().plantNames();
        List<String> sorted = new ArrayList<>(names);
        sorted.sort(String.CASE_INSENSITIVE_ORDER);
        assertEquals(sorted, names, "The catalog page is not in A-Z order");
    }

    @Then("each plant on the catalog page should show its name, category, price, stock badge and Buy button")
    public void cardContent() {
        for (WebElement card : pages().cards()) {
            String name = pages().text(card, ".plant-name");
            assertFalse(name.isBlank(), "A plant has no name");
            assertTrue(pages().text(card, ".plant-category").matches(".+ > .+"), "Wrong category: " + name);
            assertTrue(pages().text(card, ".plant-price").matches("[\\d,]+\\.\\d{2}"), "Wrong price: " + name);
            assertFalse(pages().text(card, ".stock-badge").isBlank(), "No stock badge: " + name);
            assertTrue(card.findElement(By.cssSelector(".btn-buy")).isDisplayed(), "No Buy button: " + name);
        }
    }

    @Then("the catalog page should show the Boston Fern")
    public void showsFern() {
        List<String> names = pages().plantNames();
        assertTrue(names.contains(ctx.itemName), ctx.itemName + " not found in " + names);
    }

    @Then("every plant name on the catalog page should contain {string}")
    public void namesContain(String text) {
        for (String name : pages().plantNames()) {
            assertTrue(name.toLowerCase().contains(text.toLowerCase()), "Unexpected plant: " + name);
        }
    }

    @Then("the catalog page should show only the plants of the first main category")
    public void onlyFirstCategoryPlants() {
        assertEquals(Set.copyOf(data.expectedPlantIds), Set.copyOf(pages().plantIds()), "Wrong plants after filtering");
    }

    @Then("the plants on the catalog page should be ordered from the highest to the lowest price")
    public void sortedByPriceDescending() {
        List<BigDecimal> prices = pages().prices();
        List<BigDecimal> sorted = new ArrayList<>(prices);
        sorted.sort(Comparator.reverseOrder());
        assertTrue(prices.size() >= 3, "Too few plants to check the order: " + prices);
        assertEquals(sorted, prices, "The catalog page is not ordered by price");
    }

    @Then("that plant on the catalog page should have a/an {word} badge with the text {string}")
    public void badge(String colour, String text) {
        WebElement badge = pages().badge(pages().card(data.plantId));
        assertEquals(text, badge.getText(), "Wrong stock badge text");
        assertEquals(BADGE_COLOURS.get(colour), pages().backgroundColour(badge), "Wrong stock badge colour");
    }

    @Then("the Buy button of that plant on the catalog page should be enabled")
    public void buyEnabled() {
        assertTrue(pages().buyButton(pages().card(data.plantId)).isEnabled(), "Buy button is disabled");
    }

    @Then("the Buy button of that plant on the catalog page should be disabled")
    public void buyDisabled() {
        assertFalse(pages().buyButton(pages().card(data.plantId)).isEnabled(), "Buy button is enabled");
    }

    @Then("the catalog details page should show that plant with price {string} and stock badge {string}")
    public void detailsContent(String price, String badge) {
        assertEquals(ctx.itemName, pages().detail("plant-name").getText(), "Wrong name");
        assertEquals(categoryPath, pages().detail("plant-category").getText(), "Wrong category");
        assertEquals(price, pages().detail("plant-price").getText(), "Wrong price");
        assertEquals(badge, pages().detail("stock-badge").getText(), "Wrong stock badge");
    }

    @Then("the catalog details page should show the Buy button and the {string} link")
    public void detailsActions(String link) {
        assertTrue(pages().detail("buy-button").isEnabled(), "Buy button is disabled");
        assertEquals(link, pages().detail("back-to-catalog").getText().trim(), "Wrong link text");
    }

    @Then("the catalog details page should not show any plant details")
    public void noDetails() { assertFalse(pages().detailsShown(), "Plant details are shown"); }

    @Then("the catalog should send me to the Client login page")
    public void sentToLogin() { pages().waitForLoginPage(); }

    @Then("I should be on the buy page of that catalog plant")
    public void onBuyPage() {
        assertEquals(ctx.itemName, pages().buyPart("buy-plant-name").getText(), "Wrong plant on the buy page");
        assertTrue(pages().onBuyPage(data.plantId), "Not on the buy page of the plant");
    }

    @Then("the catalog buy page should show quantity {int} and total price {string}")
    public void quantityAndTotal(int quantity, String total) {
        assertEquals(String.valueOf(quantity), pages().quantity(), "Wrong quantity");
        assertEquals(total, pages().buyPart("buy-total-price").getText(), "Wrong total price");
    }

    @Then("the quantity error on the catalog buy page should be {string}")
    public void quantityError(String message) {
        assertEquals(message, pages().buyPart("buy-quantity-error").getText(), "Wrong quantity error");
    }

    @Then("the Confirm Purchase button on the catalog buy page should be disabled")
    public void confirmDisabled() {
        assertFalse(pages().buyPart("confirm-purchase").isEnabled(), "Confirm Purchase is enabled");
    }

    @Then("the catalog purchase should take me to My Purchases")
    public void onPurchasesPage() { pages().waitForPurchasesPage(); }

    @Then("My Purchases should list that catalog plant with quantity {int} and total price {string}")
    public void purchaseListed(int quantity, String total) {
        WebElement row = pages().purchaseRow(ctx.itemName);
        assertEquals(String.valueOf(quantity), pages().text(row, ".purchase-quantity"), "Wrong quantity");
        assertEquals(total, pages().text(row, ".purchase-total"), "Wrong total price");
    }
}
