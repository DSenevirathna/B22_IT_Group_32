package qa.automation.common;

import io.restassured.response.Response;
import org.openqa.selenium.WebDriver;

public class TestContext {
    public String token;
    public Response response;
    public WebDriver driver;
    public String itemName;     // the unique name a scenario created
}