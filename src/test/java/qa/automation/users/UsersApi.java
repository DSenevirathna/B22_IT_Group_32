package qa.automation.users;

import static io.restassured.RestAssured.given;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import qa.automation.common.CommonApi;
import qa.automation.common.TestData;
import qa.automation.plant.PlantApi;

public class UsersApi {
    public static final String PASSWORD = "Buyer@123";

    // registers a brand-new Client and returns the username
    public static String registerClient() {
        String username = TestData.unique("um");
        given().contentType(ContentType.JSON)
                .body("""
      {"username":"%s","fullName":"Auto Buyer","email":"%s@test.com","password":"%s","confirmPassword":"%s"}
      """.formatted(username, username, PASSWORD, PASSWORD))
                .post("/api/client/public/auth/register")   // check this path and the fields in Swagger
                .then().statusCode(201);
        return username;
    }

        public static String token(String username) {
        return given().contentType(ContentType.JSON)
                .body("""
                      {"username":"%s","password":"%s"}
                      """.formatted(username, PASSWORD))
                .post("/api/client/public/auth/login")
                .then().log().ifValidationFails().statusCode(200).extract().path("data.token");
    }

    public static int createPlant(String name) {
        String admin = CommonApi.adminToken();
        int subId = TestData.createSubCategory(admin);
        return PlantApi.create(admin, subId, name, "12.5", "10")
                .then().statusCode(201).extract().path("data.id");
    }

    public static Response buy(String token, int plantId) {
        Response r = given().header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body("""
      {"plantId":%d,"quantity":1}
      """.formatted(plantId))
                .post("/api/client/purchases");
        r.then().statusCode(201);
        return r;
    }

    public static Response myPurchases(String token) {
        return given().header("Authorization", "Bearer " + token)
                .queryParam("page", 1).queryParam("size", 10)
                .queryParam("sortBy", "purchaseDate").queryParam("sortDir", "desc")
                .get("/api/client/purchases");
    }
}
