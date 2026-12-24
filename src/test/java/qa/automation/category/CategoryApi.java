package qa.automation.category;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import static io.restassured.RestAssured.given;

/** Reusable Rest Assured calls for the Category Management Admin APIs. */
public class CategoryApi {
    private static final String CATEGORIES = "/api/admin/categories";
    private static final String PLANTS = "/api/admin/plants";

    // Starts from the clock so reruns get new names; the counter stops two names in the same millisecond clashing.
    private static final AtomicLong SEQ = new AtomicLong(System.currentTimeMillis() % 100_000_000L);

    /** A 2-character prefix plus 8 digits = exactly 10 characters, the maximum category name length. */
    public static String uniqueName(String twoCharPrefix) {
        return twoCharPrefix + String.format("%08d", SEQ.incrementAndGet() % 100_000_000L);
    }

    /** 7 unique digits, used as a shared search token inside several category names. */
    public static String uniqueDigits7() {
        return String.format("%07d", SEQ.incrementAndGet() % 10_000_000L);
    }

    private static RequestSpecification as(String token) {
        return given().header("Authorization", "Bearer " + token).contentType(ContentType.JSON);
    }

    private static String json(String s) {
        return s == null ? "null" : "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }

    public static Response create(String token, String name, Integer parentId) {
        String body = "{\"name\":" + json(name) + ",\"parentId\":" + parentId + "}";
        return as(token).body(body).post(CATEGORIES);
    }

    public static Response list(String token, Map<String, ?> query) {
        return as(token).queryParams(query).get(CATEGORIES);
    }

    /** Main categories only (the Parent Category dropdown list). */
    public static Response mainCategories(String token) {
        return as(token).queryParam("size", 100).get(CATEGORIES + "/main");
    }

    /** Sub-categories only (the Plant Category dropdown list). */
    public static Response subCategories(String token) {
        return as(token).queryParam("size", 100).get(CATEGORIES + "/sub");
    }

    public static Response getById(String token, long id) {
        return as(token).get(CATEGORIES + "/" + id);
    }

    public static Response delete(String token, long id) {
        return as(token).delete(CATEGORIES + "/" + id);
    }

    public static Response createPlant(String token, String name, int subCategoryId) {
        String body = "{\"name\":" + json(name) + ",\"categoryId\":" + subCategoryId
                + ",\"price\":10.00,\"quantity\":5}";
        return as(token).body(body).post(PLANTS);
    }

    public static Response deletePlant(String token, int id) {
        return as(token).delete(PLANTS + "/" + id);
    }

    /** The category records of a list response, whether "data" is the list itself or a page object holding it. */
    @SuppressWarnings("unchecked")
    public static List<Map<String, Object>> records(Response response) {
        Object data = response.jsonPath().get("data");
        if (data instanceof List) return (List<Map<String, Object>>) data;
        if (data instanceof Map<?, ?> page) {
            for (String key : new String[]{"content", "items", "records", "categories"}) {
                if (page.get(key) instanceof List) return (List<Map<String, Object>>) page.get(key);
            }
            for (Object value : page.values()) {
                if (value instanceof List) return (List<Map<String, Object>>) value;
            }
        }
        return Collections.emptyList();
    }

    public static Integer idOf(Map<String, Object> record) {
        Object id = record.get("id");
        return id == null ? null : ((Number) id).intValue();
    }

    /** The parent's id, read from "parentId" or from a nested "parent" object; null for a main category. */
    public static Integer parentIdOf(Map<String, Object> record) {
        Object value = record.get("parentId");
        if (value == null && record.get("parent") instanceof Map<?, ?> parent) value = parent.get("id");
        return value == null ? null : ((Number) value).intValue();
    }
}
