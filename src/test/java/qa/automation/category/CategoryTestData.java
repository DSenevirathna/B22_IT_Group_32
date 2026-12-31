package qa.automation.category;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.restassured.response.Response;
import qa.automation.common.CommonApi;
import qa.automation.common.TestData;
import qa.automation.plant.PlantApi;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Creates the categories a scenario needs and deletes them when it ends.
// Cucumber gives the API steps and the UI steps the same object within one scenario.
public class CategoryTestData {
    private final List<Integer> categoryIds = new ArrayList<>();
    private final List<Integer> plantIds = new ArrayList<>();
    private final List<String> uiNames = new ArrayList<>();
    private final Map<String, Integer> idsByLetter = new HashMap<>();
    private final String base = uniqueName();
    private String token;

    private String token() {
        if (token == null) token = CommonApi.adminToken();
        return token;
    }

    // category names can have at most 10 characters, so the prefix is 1 or 2 letters
    public String uniqueName() { return TestData.unique("C"); }

    public int createCategory(String name, Integer parentId) {
        Response response = CategoryApi.create(token(), name, parentId);
        response.then().statusCode(201);
        track(response);
        return response.jsonPath().getInt("data.id");
    }

    // remembers a category for the clean-up, if the API created it
    public void track(Response response) {
        if (response.statusCode() == 201) categoryIds.add(response.jsonPath().getInt("data.id"));
    }

    // ---- a set of related categories; feature files call them by one letter ----

    // The letter is added to a base that is unique for the scenario: "A" is e.g. C12345678A.
    // Searching for the base therefore lists only the categories of this scenario.
    public String base() { return base; }

    public String name(String letter) { return base + letter; }

    public int id(String letter) { return idsByLetter.get(letter); }

    // "A, B, C" -> the three full names; "—" (no parent) stays as it is
    public List<String> names(String letters) {
        List<String> names = new ArrayList<>();
        for (String letter : letters.split(", ")) names.add("—".equals(letter) ? letter : name(letter));
        return names;
    }

    private void add(String letter, Integer parentId) {
        idsByLetter.put(letter, createCategory(name(letter), parentId));
    }

    // Creates the rows from top to bottom, so a parent must come before its sub-categories.
    // An empty parent cell creates a main category.
    @Given("these categories exist:")
    public void categoriesExist(DataTable table) {
        for (Map<String, String> row : table.asMaps()) {
            String parent = row.get("parent");
            add(row.get("name"), parent == null ? null : id(parent));
        }
    }

    @Given("at least 11 categories exist")
    public void elevenExist() {
        for (char letter = 'a'; letter <= 'k'; letter++) add(String.valueOf(letter), null);
    }

    public void createPlant(int subCategoryId, String name) {
        Response response = PlantApi.create(token(), subCategoryId, name, "5", "10");
        response.then().statusCode(201);
        plantIds.add(response.jsonPath().getInt("data.id"));
    }

    // remembers a category that is created in the browser, where the test does not see its ID
    public void trackName(String name) { uiNames.add(name); }

    // the categories with exactly this name (ignoring case), as the API returns them
    public List<Map<String, Object>> findByName(String name) {
        List<Map<String, Object>> found =
                CategoryApi.list(token(), Map.of("search", name)).jsonPath().getList("data.content");
        return found.stream().filter(c -> name.equalsIgnoreCase((String) c.get("name"))).toList();
    }

    public List<Integer> subCategoryIds() {
        return CategoryApi.subCategories(token()).jsonPath().getList("data.id", Integer.class);
    }

    public int totalCategories() {
        return CategoryApi.listPage(token(), 1, 10).jsonPath().getInt("data.totalElements");
    }

    @After("@cm")
    public void deleteCreatedData() {
        for (int id : plantIds) CategoryApi.deletePlant(token(), id);
        for (String name : uiNames) {
            for (Map<String, Object> category : findByName(name)) {
                Integer id = (Integer) category.get("id");
                if (!categoryIds.contains(id)) categoryIds.add(id);
            }
        }
        Collections.reverse(categoryIds);   // sub-categories before their parents
        for (int id : categoryIds) CategoryApi.delete(token(), id);
    }
}
