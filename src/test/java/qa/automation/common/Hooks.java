package qa.automation.common;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.restassured.RestAssured;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.chrome.ChromeDriver;

public class Hooks {
    private final TestContext ctx;
    public Hooks(TestContext ctx) { this.ctx = ctx; }

    @Before
    public void setBaseUrl() { RestAssured.baseURI = Config.BASE_URL; }

    @Before("@ui")
    public void startBrowser() {
        ctx.driver = new ChromeDriver();
        ctx.driver.manage().window().maximize();
    }

    @After("@ui")
    public void closeBrowser(Scenario scenario) {
        if (ctx.driver == null) return;
        if (scenario.isFailed()) {
            byte[] png = ((TakesScreenshot) ctx.driver).getScreenshotAs(OutputType.BYTES);
            scenario.attach(png, "image/png", "failure screenshot");
        }
        ctx.driver.quit();
    }
}