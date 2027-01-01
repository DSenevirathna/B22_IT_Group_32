package qa.automation.registration;

import java.security.SecureRandom;
import java.util.LinkedHashMap;
import java.util.Map;

import qa.automation.common.TestData;

// Holds the details one scenario registered with
public class RegistrationTestData {
    public static final String FULL_NAME = "Nimal Perera";
    public static final String PASSWORD = "Secret@123";
    private static final String LETTERS = "abcdefghijklmnopqrstuvwxyz";
    private static final SecureRandom RANDOM = new SecureRandom();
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

    // "{unique}" in a feature file value is replaced with this scenario's suffix
    public String fill(String value) {
        return value.replace("{unique}", suffix);
    }
    
    // a valid username of exactly the given length: random letters, plus this run's digits when it is long enough
    public String usernameOfLength(int length) {
        int digitCount = length >= 8 ? Math.min(suffix.length(), length - 4) : 0;
        StringBuilder name = new StringBuilder();
        for (int i = 0; i < length - digitCount; i++) name.append(LETTERS.charAt(RANDOM.nextInt(LETTERS.length())));
        return name + suffix.substring(suffix.length() - digitCount);
    }
    
    // a valid-format email of the given length
    public String emailOfLength(int length) {
        String domain = "@test.com";
        StringBuilder local = new StringBuilder("e" + suffix);
        while (local.length() < length - domain.length()) local.append('a');
        return local.substring(0, length - domain.length()) + domain;
    }
}