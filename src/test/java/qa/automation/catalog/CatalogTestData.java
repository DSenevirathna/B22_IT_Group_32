package qa.automation.catalog;

import io.cucumber.java.After;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import qa.automation.common.CommonApi;
import qa.automation.common.TestData;
import qa.automation.plant.PlantApi;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import static io.restassured.RestAssured.given;

// Creates the categories and plants a scenario needs and deletes them when it ends.
public class CatalogTestData {
    // what the Given steps created, used by both the API and the UI steps
    public int mainCategoryId;
    public int plantId;
    public final List<Integer> expectedPlantIds = new ArrayList<>();

    private final List<Integer> saleIds = new ArrayList<>();
    private final List<Integer> plantIds = new ArrayList<>();
    private final List<Integer> categoryIds = new ArrayList<>();
    private String adminToken;

    // the catalog is public, but only an Admin can create test data
    private String adminToken() {
        if (adminToken == null) adminToken = CommonApi.adminToken();
        return adminToken;
    }

    public int createMainCategory() { return createMainCategory(TestData.unique("M")); }

    public int createMainCategory(String name) { return createCategory(name, null); }

    public int createSubCategory(int mainId) { return createSubCategory(mainId, TestData.unique("S")); }

    public int createSubCategory(int mainId, String name) { return createCategory(name, mainId); }

    private int createCategory(String name, Integer parentId) {
        String body = String.format("{\"name\":\"%s\",\"parentId\":%s}", name, parentId);
        int id = given().header("Authorization", "Bearer " + adminToken())
                .contentType(ContentType.JSON).body(body)
                .post("/api/admin/categories")
                .then().statusCode(201).extract().path("data.id");
        categoryIds.add(id);
        return id;
    }

    public int createPlant(int subCategoryId, String name, String price, String quantity) {
        Response response = PlantApi.create(adminToken(), subCategoryId, name, price, quantity);
        response.then().statusCode(201);
        int id = response.jsonPath().getInt("data.id");
        plantIds.add(id);
        return id;
    }

    // remembers a purchase for the clean-up, if the API created it
    public void trackPurchase(Response response) {
        if (response.statusCode() == 201) saleIds.add(response.jsonPath().getInt("data.id"));
    }

    @After("@cp")
    public void deleteCreatedData() {
        for (int id : saleIds) delete("/api/admin/sales/" + id);   // a plant with sales cannot be deleted
        for (int id : plantIds) delete("/api/admin/plants/" + id);
        Collections.reverse(categoryIds);   // sub-categories before their main category
        for (int id : categoryIds) delete("/api/admin/categories/" + id);
    }

    private void delete(String path) {
        given().header("Authorization", "Bearer " + adminToken()).delete(path).then().statusCode(200);
    }
}
