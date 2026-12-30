package qa.automation.category;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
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

    public static Response listPage(String token, int page, int size) {
        return auth(token).queryParam("page", page).queryParam("size", size).get(PATH);
    }
}
