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
    private final List<Integer> categoryIds = new ArrayList<>();
    private String token;
    private Category subcategory;
    private String uiPlantName;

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
            Category parent = createMainCategory();
            subcategory = createCategory(uniqueCategoryName("S"), parent.id());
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
        if (response.statusCode() == 201) {
            plantIds.add(response.jsonPath().getInt("data.id"));
        }
        return response;
    }

    int createExistingPlant(String name, String price, String quantity) {
        return createPlant(subcategory(), name, price, quantity)
                .then().statusCode(201).extract().path("data.id");
    }

    void trackUiSubmission(String name) {
        uiPlantName = name;
    }

    private void findSubmittedPlant() {
        int page = 0;
        int totalPages;
        do {
            Response response = PlantApi.findByName(token(), uiPlantName, page);
            response.then().statusCode(200);
            List<Map<String, Object>> matches = response.jsonPath().getList("data.content");
            assertNotNull(matches, "Expected the plant search response to contain data.content");
            for (Map<String, Object> plant : matches) {
                if (uiPlantName.equals(plant.get("name"))
                        && belongsToScenarioSubcategory(plant)) {
                    plantIds.add(((Number) plant.get("id")).intValue());
                }
            }
            totalPages = response.jsonPath().getInt("data.totalPages");
            page++;
        } while (page < totalPages);
    }

    private boolean belongsToScenarioSubcategory(Map<String, Object> plant) {
        Integer categoryId = PlantApi.categoryId(plant);
        if (categoryId != null) {
            return categoryId == subcategory.id();
        }
        return subcategory.name().equals(plant.get("categoryName"))
                || subcategory.name().equals(plant.get("category"));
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
}
