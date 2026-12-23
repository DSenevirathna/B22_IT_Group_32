package qa.automation.common;

public class Config {
    public static final String BASE_URL = System.getProperty("base.url", "http://localhost:8080");
    public static final String ADMIN_USER = "admin";
    public static final String ADMIN_PASS = "Admin@123";
    public static final String CLIENT_USER = "user";
    public static final String CLIENT_PASS = "User@123";
}