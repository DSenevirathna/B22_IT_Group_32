package qa.automation.plant;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import static io.restassured.RestAssured.given;

public class PlantApi {

    private static String body(int categoryId, String name, String price, String qty) {
        return String.format("{\"name\":\"%s\",\"categoryId\":%d,\"price\":%s,\"quantity\":%s}",
                name, categoryId, price, qty);
    }

    public static Response create(String token, int categoryId, String name, String price, String qty) {
        return given().header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON).body(body(categoryId, name, price, qty))
                .post("/api/admin/plants");
    }

    public static Response update(String token, int plantId, int categoryId, String name, String price, String qty) {
        return given().header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON).body(body(categoryId, name, price, qty))
                .put("/api/admin/plants/" + plantId);
    }

    public static Response get(String token, int plantId) {
        return given().header("Authorization", "Bearer " + token).get("/api/admin/plants/" + plantId);
    }

    public static Response list(String token, int size) {
        return given().header("Authorization", "Bearer " + token).queryParam("size", size).get("/api/admin/plants");
    }
}