package qa.automation.registration;

import java.util.LinkedHashMap;
import java.util.Map;

import qa.automation.common.TestData;

// Holds the details one scenario registered with
public class RegistrationTestData {
    public static final String FULL_NAME = "Nimal Perera";
    public static final String PASSWORD = "Secret@123";

    public final String suffix = TestData.unique("");   // 8 digits, new for every scenario
    public String username;
    public String email;
    public String password = PASSWORD;

    // a body with a username and email no other run has used
    public Map<String, String> validBody() {
        username = "reg" + suffix;
        email = "reg" + suffix + "@test.com";
        Map<String, String> body = new LinkedHashMap<>();
        body.put("fullName", FULL_NAME);
        body.put("email", email);
        body.put("username", username);
        body.put("password", PASSWORD);
        body.put("confirmPassword", PASSWORD);
        return body;
    }
}