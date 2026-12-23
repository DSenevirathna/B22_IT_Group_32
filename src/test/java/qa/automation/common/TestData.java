package qa.automation.common;

import io.restassured.http.ContentType;
import static io.restassured.RestAssured.given;

public class TestData {
    // unique(prefix) keeps names short enough for the app's length limits
    public static String unique(String prefix) {
        return prefix + (System.currentTimeMillis() % 100000000L);
    }

    private static int createCategory(String token, String name, String parentId) {
        String body = String.format("{\"name\":\"%s\",\"parentId\":%s}", name, parentId);
        return given().header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON).body(body)
                .post("/api/admin/categories")
                .then().statusCode(201).extract().path("data.id");
    }

    public static int createMainCategory(String token) {
        return createCategory(token, unique("M"), "null");
    }

    public static int createSubCategory(String token) {
        int main = createMainCategory(token);
        return createCategory(token, unique("S"), String.valueOf(main));
    }
}