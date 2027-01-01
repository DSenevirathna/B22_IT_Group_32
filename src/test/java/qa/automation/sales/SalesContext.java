package qa.automation.sales;

import io.restassured.path.json.JsonPath;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.Map;

// the test data of one scenario, shared by SalesApiSteps and SalesUiSteps
public class SalesContext {
    public static final ZoneId SRI_LANKA = ZoneId.of("Asia/Colombo");

    public record Plant(int id, String name) { }

    public final Map<String, Plant> plants = new LinkedHashMap<>();   // every plant the scenario created
    public Integer subCategoryId;
    public Plant plant;                // "the plant for sale"
    public int saleId;                 // "that sale"
    public Instant soldAt;
    public JsonPath dashboardBefore;

    public LocalDate soldDay() { return soldAt.atZone(SRI_LANKA).toLocalDate(); }

    public String nameOf(String plant) { return plants.get(plant).name(); }
}
