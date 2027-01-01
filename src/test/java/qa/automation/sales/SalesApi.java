package qa.automation.sales;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.Map;
import static io.restassured.RestAssured.given;

public class SalesApi {
    private static final String SALES = "/api/admin/sales";
    private static final String PLANTS = "/api/admin/plants";
    private static final String CATEGORIES = "/api/admin/categories";

    private static RequestSpecification as(String token) {
        return given().header("Authorization", "Bearer " + token);
    }

    private static Response postSale(String token, String body) {
        return as(token).contentType(ContentType.JSON).body(body).post(SALES);
    }

    // quantity is a Number so that a decimal such as 2.5 can be sent too
    public static Response sell(String token, int plantId, Number quantity) {
        return postSale(token, String.format("{\"plantId\":%d,\"quantity\":%s}", plantId, quantity));
    }

    public static Response sellWithQuantityTwice(String token, int plantId, int quantity) {
        return postSale(token, String.format("{\"plantId\":%d,\"quantity\":%d,\"quantity\":%d}",
                plantId, quantity, quantity));
    }

    public static Response list(String token, Map<String, ?> query) {
        return as(token).queryParams(query).get(SALES);
    }

    public static Response delete(String token, int saleId) {
        return as(token).delete(SALES + "/{id}", saleId);
    }

    public static Response dashboardSummary(String token) {
        return as(token).get("/api/admin/dashboard/summary");
    }

    // the plant and category calls below only prepare, check and remove the data a sale needs
    public static Response createPlant(String token, int subCategoryId, String name, String price, int stock) {
        return as(token).contentType(ContentType.JSON)
                .body(String.format("{\"name\":\"%s\",\"categoryId\":%d,\"price\":%s,\"quantity\":%d}",
                        name, subCategoryId, price, stock))
                .post(PLANTS);
    }

    public static Response getPlant(String token, int plantId) {
        return as(token).get(PLANTS + "/{id}", plantId);
    }

    public static Response deletePlant(String token, int plantId) {
        return as(token).delete(PLANTS + "/{id}", plantId);
    }

    public static Response getCategory(String token, int categoryId) {
        return as(token).get(CATEGORIES + "/{id}", categoryId);
    }

    public static Response deleteCategory(String token, int categoryId) {
        return as(token).delete(CATEGORIES + "/{id}", categoryId);
    }
}
