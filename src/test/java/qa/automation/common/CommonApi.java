package qa.automation.common;

import io.restassured.http.ContentType;
import static io.restassured.RestAssured.given;

public class CommonApi {
    private static String login(String path, String user, String pass) {
        return given().contentType(ContentType.JSON)
                .body(String.format("{\"username\":\"%s\",\"password\":\"%s\"}", user, pass))
                .post(path).then().statusCode(200).extract().path("data.token");
    }
    public static String adminToken()  { return login("/api/admin/auth/login", Config.ADMIN_USER, Config.ADMIN_PASS); }
    public static String clientToken() { return login("/api/client/public/auth/login", Config.CLIENT_USER, Config.CLIENT_PASS); }
}