package qa.automation.plant;

import groovy.json.JsonOutput;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class PlantApi {
    private static final String PLANTS = "/api/admin/plants";
    private static final String CATEGORIES = "/api/admin/categories";

    private static RequestSpecification asAdmin(String token) {
        return given().header("Authorization", "Bearer " + token);
    }

    private static String body(int categoryId, String name, String price, String quantity) {
        return JsonOutput.toJson(Map.of(
                "name", name,
                "categoryId", categoryId,
                "price", new BigDecimal(price),
                "quantity", Integer.parseInt(quantity)));
    }

    public static Response create(String token, int categoryId, String name, String price, String quantity) {
        return asAdmin(token).contentType(ContentType.JSON)
                .body(body(categoryId, name, price, quantity))
                .post(PLANTS);
    }

    public static Response update(String token, int plantId, int categoryId, String name, String price, String quantity) {
        return asAdmin(token).contentType(ContentType.JSON)
                .body(body(categoryId, name, price, quantity))
                .put(PLANTS + "/{id}", plantId);
    }

    public static Response get(String token, int plantId) {
        return asAdmin(token).get(PLANTS + "/{id}", plantId);
    }

    public static Response list(String token, int size) {
        return asAdmin(token).queryParam("size", size).get(PLANTS);
    }

    static Response findByName(String token, String name, int page) {
        return asAdmin(token).queryParam("search", name)
                .queryParam("page", page)
                .queryParam("size", 100)
                .get(PLANTS);
    }

    static Response createCategory(String token, String name, Integer parentId) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("name", name);
        payload.put("parentId", parentId);
        return asAdmin(token).contentType(ContentType.JSON)
                .body(JsonOutput.toJson(payload))
                .post(CATEGORIES);
    }

    static Response deleteCategory(String token, int id) {
        return asAdmin(token).delete(CATEGORIES + "/{id}", id);
    }

    static Response deletePlant(String token, int id) {
        return asAdmin(token).delete(PLANTS + "/{id}", id);
    }

    static Integer categoryId(Map<String, ?> plant) {
        if (plant.get("categoryId") instanceof Number id) {
            return id.intValue();
        }
        if (plant.get("category") instanceof Map<?, ?> category && category.get("id") instanceof Number id) {
            return id.intValue();
        }
        return null;
    }
}
