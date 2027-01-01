package qa.automation.registration;

import java.util.Map;

import static io.restassured.RestAssured.given;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

// Registration requests send no token, so the caller is a Guest 
public class RegistrationApi {
    private static final String REGISTER = "/api/client/public/auth/register";
    private static final String CLIENT_LOGIN = "/api/client/public/auth/login";
    private static final String ADMIN_USERS = "/api/admin/users";

    public static Response register(Map<String, String> fields) {
        return registerJson(toJson(fields));
    }

    public static Response registerJson(String json) {
        return given().contentType(ContentType.JSON).body(json).post(REGISTER);
    }

    public static Response clientLogin(String username, String password) {
        return given().contentType(ContentType.JSON)
                .body(toJson(Map.of("username", username, "password", password)))
                .post(CLIENT_LOGIN);
    }

    // finds the id of a client in the Admin user list (Admin token needed)
    public static int findUserId(String adminToken, String username) {
        return given().header("Authorization", "Bearer " + adminToken)
                .queryParam("search", username)
                .get(ADMIN_USERS)
                .then().statusCode(200)
                .extract().path("data.content.find { it.username == '" + username + "' }.id");
    }

    public static void deactivate(String adminToken, int userId) {
        given().header("Authorization", "Bearer " + adminToken)
                .patch(ADMIN_USERS + "/" + userId + "/deactivate")
                .then().statusCode(200);
    }

    // builds a JSON object from text fields
    static String toJson(Map<String, String> fields) {
        StringBuilder json = new StringBuilder("{");
        for (Map.Entry<String, String> e : fields.entrySet()) {
            if (json.length() > 1) json.append(',');
            json.append('"').append(escape(e.getKey())).append("\":\"").append(escape(e.getValue())).append('"');
        }
        return json.append('}').toString();
    }

    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}