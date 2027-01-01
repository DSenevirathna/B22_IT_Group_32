package qa.automation.plant;

import io.cucumber.java.After;
import io.restassured.response.Response;
import org.junit.jupiter.api.function.Executable;
import qa.automation.common.CommonApi;
import qa.automation.common.TestContext;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PlantTestData {
    record Category(int id, String name) {}

    private final TestContext context;
    private final Set<Integer> plantIds = new LinkedHashSet<>();
    private final Set<Integer> saleIds = new LinkedHashSet<>();
    private final List<Integer> categoryIds = new ArrayList<>();
    private String token;
    private Category parentCategory;
    private Category subcategory;
    private String uiPlantName;
    private Integer submittedUiPlantId;

    public PlantTestData(TestContext context) {
        this.context = context;
    }

    String token() {
        if (token == null) {
            token = context.token != null ? context.token : CommonApi.adminToken();
        }
        return token;
    }

    static String uniqueName(String prefix) {
        return prefix + UUID.randomUUID().toString().substring(0, 12).replace("-", "");
    }

    private static String uniqueCategoryName(String prefix) {
        // Category names must be between 3 and 10 characters.
        return prefix + UUID.randomUUID().toString().substring(0, 8);
    }

    Category createMainCategory() {
        return createCategory(uniqueCategoryName("M"), null);
    }

    Category subcategory() {
        if (subcategory == null) {
            parentCategory = createMainCategory();
            subcategory = createSubcategory(parentCategory);
        }
        return subcategory;
    }

    private Category createCategory(String name, Integer parentId) {
        int id = PlantApi.createCategory(token(), name, parentId)
                .then().log().ifValidationFails().statusCode(201).extract().path("data.id");
        categoryIds.add(id);
        return new Category(id, name);
    }

    Response createPlant(Category category, String name, String price, String quantity) {
        Response response = PlantApi.create(token(), category.id(), name, price, quantity);
        trackCreatedPlant(response);
        return response;
    }

    int createExistingPlant(String name, String price, String quantity) {
        return createPlant(subcategory(), name, price, quantity)
                .then().statusCode(201).extract().path("data.id");
    }

    void trackUiSubmission(String name) {
        uiPlantName = name.trim();
    }

    Response savedUiPlant() {
        findSubmittedPlant();
        if (submittedUiPlantId == null) {
            return null;
        }
        Response details = PlantApi.get(token(), submittedUiPlantId);
        details.then().log().ifValidationFails().statusCode(200);
        return details;
    }

    private void findSubmittedPlant() {
        if (uiPlantName == null || submittedUiPlantId != null) {
            return;
        }
        Response firstPage = PlantApi.listFirstPage(token());
        trackSubmittedPlants(firstPage);
        if (submittedUiPlantId != null) {
            return;
        }
        int totalPages = firstPage.jsonPath().getInt("data.totalPages");
        if (totalPages <= 1) {
            return;
        }
        // The API reports its default page number. Continue from that page.
        int firstPageNumber = firstPage.jsonPath().getInt("data.page");
        for (int offset = 1; offset < totalPages && submittedUiPlantId == null; offset++) {
            trackSubmittedPlants(PlantApi.listPage(token(), firstPageNumber + offset));
        }
    }

    private void trackSubmittedPlants(Response response) {
        response.then().log().ifValidationFails().statusCode(200);
        List<Map<String, Object>> plants = response.jsonPath().getList("data.content");
        assertNotNull(plants, "Expected the plant list response to contain data.content");
        for (Map<String, Object> plant : plants) {
            if (!uiPlantName.equals(plant.get("name"))) {
                continue;
            }
            int id = ((Number) plant.get("id")).intValue();
            if (belongsToScenarioSubcategory(plant, id)) {
                plantIds.add(id);
                submittedUiPlantId = id;
                return;
            }
        }
    }

    private boolean belongsToScenarioSubcategory(Map<String, Object> plant, int id) {
        Integer categoryId = PlantApi.categoryId(plant);
        if (categoryId != null) {
            return categoryId == subcategory.id();
        }
        Response details = PlantApi.get(token(), id);
        details.then().log().ifValidationFails().statusCode(200);
        Map<String, Object> savedPlant = details.jsonPath().getMap("data");
        assertNotNull(savedPlant, "Expected plant details to verify cleanup ownership");
        return Integer.valueOf(subcategory.id()).equals(PlantApi.categoryId(savedPlant));
    }

    void deleteExistingPlant(int id) {
        Response response = PlantApi.deletePlant(token(), id);
        assertTrue(response.statusCode() == 200 || response.statusCode() == 204,
                () -> "Could not delete plant " + id + ". HTTP " + response.statusCode());
        plantIds.remove(id);
    }

    @After("@pm")
    public void cleanUp() {
        List<Executable> cleanup = new ArrayList<>();
        if (uiPlantName != null) {
            try {
                findSubmittedPlant();
            } catch (RuntimeException | AssertionError failure) {
                cleanup.add(() -> { throw failure; });
            }
        }
        for (int id : saleIds) {
            cleanup.add(() -> verifyCleanup(PlantApi.deleteSale(token(), id), "sale", id));
        }
        for (int id : plantIds) {
            cleanup.add(() -> verifyCleanup(PlantApi.deletePlant(token(), id), "plant", id));
        }
        List<Integer> categories = new ArrayList<>(categoryIds);
        Collections.reverse(categories);
        for (int id : categories) {
            cleanup.add(() -> verifyCleanup(PlantApi.deleteCategory(token(), id), "category", id));
        }
        assertAll("Plant Management cleanup", cleanup);
    }

    private static void verifyCleanup(Response response, String resource, int id) {
        int status = response.statusCode();
        assertTrue(status == 200 || status == 204 || status == 404,
                () -> "Could not clean up " + resource + " " + id + ". HTTP " + status);
    }

    Category parentCategory() {
        subcategory();
        return parentCategory;
    }

    Category createSubcategory(Category parent) {
        return createCategory(uniqueCategoryName("S"), parent.id());
    }

    Response createPlantJson(String json) {
        Response response = PlantApi.createJson(token(), json);
        trackCreatedPlant(response);
        return response;
    }

    private void trackCreatedPlant(Response response) {
        if (response.statusCode() == 201) {
            plantIds.add(response.jsonPath().getInt("data.id"));
        }
    }

    int sellExistingPlant(int plantId) {
        assertTrue(plantIds.contains(plantId), "Can sell only a scenario-owned fixture");
        int saleId = PlantApi.sell(token(), plantId, 1)
                .then().log().ifValidationFails().statusCode(201).extract().path("data.id");
        saleIds.add(saleId);
        return saleId;
    }
}