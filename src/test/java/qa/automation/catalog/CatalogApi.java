package qa.automation.catalog;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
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

    // token null sends the request as a Guest, without an Authorization header
    public static Response buy(String token, int plantId, int quantity) {
        RequestSpecification request = given();
        if (token != null) request.header("Authorization", "Bearer " + token);
        return request.contentType(ContentType.JSON)
                .body(String.format("{\"plantId\":%d,\"quantity\":%d}", plantId, quantity))
                .post("/api/client/purchases");
    }
}
