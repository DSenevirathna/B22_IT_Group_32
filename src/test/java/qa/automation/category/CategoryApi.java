package qa.automation.category;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.Map;
import static io.restassured.RestAssured.given;

public class CategoryApi {
    private static final String PATH = "/api/admin/categories";

    private static RequestSpecification auth(String token) {
        return given().header("Authorization", "Bearer " + token);
    }

    // parentId null creates a main category
    public static Response create(String token, String name, Integer parentId) {
        String body = String.format("{\"name\":\"%s\",\"parentId\":%s}", name, parentId);
        return auth(token).contentType(ContentType.JSON).body(body).post(PATH);
    }

    public static Response delete(String token, int id) {
        return auth(token).delete(PATH + "/" + id);
    }

    // params are the query parameters of the list: search, parentId, page, size, sortBy, sortDir
    public static Response list(String token, Map<String, ?> params) {
        return auth(token).queryParams(params).get(PATH);
    }

    public static Response get(String token, int id) { return auth(token).get(PATH + "/" + id); }

    public static Response mainCategories(String token) { return auth(token).get(PATH + "/main"); }

    public static Response subCategories(String token) { return auth(token).get(PATH + "/sub"); }

    // PlantApi has no delete, and the plants a category scenario adds must be removed before the category
    public static Response deletePlant(String token, int plantId) {
        return auth(token).delete("/api/admin/plants/" + plantId);
    }

    public static Response listPage(String token, int page, int size) {
        return auth(token).queryParam("page", page).queryParam("size", size).get(PATH);
    }
}
