package qa.automation.category;

import io.cucumber.java.After;
import io.restassured.response.Response;
import qa.automation.common.CommonApi;
import qa.automation.common.TestData;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Creates the categories a scenario needs and deletes them when it ends.
// Cucumber gives the API steps and the UI steps the same object within one scenario.
public class CategoryTestData {
    private final List<Integer> categoryIds = new ArrayList<>();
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

    public int totalCategories() {
        return CategoryApi.listPage(token(), 1, 10).jsonPath().getInt("data.totalElements");
    }

    @After("@cm")
    public void deleteCreatedData() {
        Collections.reverse(categoryIds);   // sub-categories before their parents
        for (int id : categoryIds) CategoryApi.delete(token(), id);
    }
}
