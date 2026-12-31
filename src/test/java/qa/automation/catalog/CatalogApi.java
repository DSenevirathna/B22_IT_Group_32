package qa.automation.catalog;

import io.restassured.response.Response;
import java.util.Map;
import static io.restassured.RestAssured.given;

// Public catalog requests: no token is sent, so the caller is a Guest.
public class CatalogApi {
    private static final String PLANTS = "/api/client/public/plants";

    public static Response list(Map<String, ?> queryParams) {
        return given().queryParams(queryParams).get(PLANTS);
    }

    public static Response details(int plantId) {
        return given().get(PLANTS + "/" + plantId);
    }
}
