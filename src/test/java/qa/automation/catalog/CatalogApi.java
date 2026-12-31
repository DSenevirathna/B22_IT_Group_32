package qa.automation.catalog;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import java.util.Map;
import static io.restassured.RestAssured.given;

// Catalog requests send no token, so the caller is a Guest. Buying needs a Client token.
public class CatalogApi {
    private static final String PLANTS = "/api/client/public/plants";

    public static Response list(Map<String, ?> queryParams) {
        return given().queryParams(queryParams).get(PLANTS);
    }

    public static Response details(int plantId) {
        return given().get(PLANTS + "/" + plantId);
    }

    public static Response buyInfo(String token, int plantId) {
        return given().header("Authorization", "Bearer " + token).get("/api/client/plants/" + plantId + "/buy-info");
    }

    public static Response buy(String token, int plantId, int quantity) {
        return given().header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(String.format("{\"plantId\":%d,\"quantity\":%d}", plantId, quantity))
                .post("/api/client/purchases");
    }
}
