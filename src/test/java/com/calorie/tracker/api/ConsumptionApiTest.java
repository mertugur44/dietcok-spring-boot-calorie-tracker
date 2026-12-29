package com.calorie.tracker.api;

import com.calorie.tracker.entity.Consumption;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasEntry;
import static org.hamcrest.Matchers.notNullValue;

class ConsumptionApiTest extends ApiTestBase {

    private static final String PROBLEM_JSON = "application/problem+json";

    @Test
    void shouldAddConsumptionAndShowItInDay() {
        authenticated().body(request(egg.getId(), DATE, 150))
                .when().post("/api/consumptions")
                .then().statusCode(201).contentType(ContentType.JSON)
                .body("id", notNullValue())
                .body("foodName", equalTo("Haşlanmış Yumurta"))
                .body("date", equalTo("2026-01-15"))
                .body("mealType", equalTo("BREAKFAST"))
                .body("grams", equalTo(150.0f))
                .body("calories", equalTo(233));

        authenticated().when().get("/api/days/" + DATE)
                .then().statusCode(200)
                .body("totals.calories", equalTo(233))
                .body("meals.find { it.type == 'BREAKFAST' }.consumptions.foodName", contains("Haşlanmış Yumurta"));
    }

    @Test
    void shouldSummarizeOnlyOwnConsumptions() {
        recordEgg(user, 2.0);
        recordEgg(createUser("other-user"), 5.0);

        authenticated().when().get("/api/days/" + DATE)
                .then().statusCode(200)
                .body("date", equalTo("2026-01-15"))
                .body("calorieGoal", equalTo(300))
                .body("overLimit", equalTo(true))
                .body("totals.calories", equalTo(310))
                .body("totals.protein", equalTo(25.2f))
                .body("totals.carbs", equalTo(2.2f))
                .body("totals.fat", equalTo(21.2f))
                .body("meals.type", contains("BREAKFAST", "LUNCH", "DINNER", "SNACK"))
                .body("meals[0].calories", equalTo(310))
                .body("meals[1].consumptions", empty());
    }

    @Test
    void shouldReportEveryMissingField() {
        authenticated().body("{}")
                .when().post("/api/consumptions")
                .then().statusCode(400).contentType(PROBLEM_JSON)
                .body("errors", equalTo(Map.of(
                        "foodId", "Besin seçilmelidir.",
                        "date", "Tarih gereklidir.",
                        "mealType", "Öğün tipi seçilmelidir.",
                        "grams", "Miktar gereklidir.")));
    }

    @ParameterizedTest
    @CsvSource({"-1, Miktar 0'dan büyük olmalıdır.", "0, Miktar 0'dan büyük olmalıdır.", "5001, Miktar en fazla"})
    void shouldRejectGramsOutsideAllowedRange(double grams, String message) {
        authenticated().body(request(egg.getId(), DATE, grams))
                .when().post("/api/consumptions")
                .then().statusCode(400).contentType(PROBLEM_JSON).body("detail", containsString(message));

        assertThat(consumptionRepository.count()).isZero();
    }

    @Test
    void shouldRejectFutureDate() {
        authenticated().body(request(egg.getId(), LocalDate.now().plusDays(1), 100))
                .when().post("/api/consumptions")
                .then().statusCode(400).contentType(PROBLEM_JSON).body("detail", containsString("Gelecek tarih"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "not json",
            "{\"foodId\":1,\"date\":\"2026-02-30\",\"mealType\":\"LUNCH\",\"grams\":100}",
            "{\"foodId\":1,\"date\":\"2026-01-15\",\"mealType\":\"BRUNCH\",\"grams\":100}"
    })
    void shouldRejectUnreadableBody(String body) {
        authenticated().body(body)
                .when().post("/api/consumptions")
                .then().statusCode(400).contentType(PROBLEM_JSON).body("$", hasEntry("status", 400));
    }

    @Test
    void shouldRejectDateBeforeSupportedRange() {
        authenticated().body(request(egg.getId(), LocalDate.of(1899, 12, 31), 100))
                .when().post("/api/consumptions")
                .then().statusCode(400).contentType(PROBLEM_JSON).body("detail", containsString("1900-2100"));
    }

    @Test
    void shouldReturnNotFoundForUnknownFood() {
        authenticated().body(request(Long.MAX_VALUE, DATE, 100))
                .when().post("/api/consumptions")
                .then().statusCode(404).contentType(PROBLEM_JSON).body("detail", equalTo("Besin bulunamadı."));
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "2026-02-30", "1899-12-31", "2101-01-01", "+999999999-01-01"})
    void shouldRejectInvalidDay(String date) {
        authenticated().when().get("/api/days/{date}", date)
                .then().statusCode(400).contentType(PROBLEM_JSON);
    }

    @Test
    void shouldDeleteOwnConsumptionOnce() {
        Consumption consumption = recordEgg(user, 1.0);

        authenticated().when().delete("/api/consumptions/" + consumption.getId()).then().statusCode(204);
        authenticated().when().delete("/api/consumptions/" + consumption.getId())
                .then().statusCode(404).contentType(PROBLEM_JSON);
    }

    @Test
    void shouldNotDeleteAnotherUsersConsumption() {
        Consumption consumption = recordEgg(createUser("other-user"), 1.0);

        authenticated().when().delete("/api/consumptions/" + consumption.getId())
                .then().statusCode(403).contentType(PROBLEM_JSON);

        assertThat(consumptionRepository.existsById(consumption.getId())).isTrue();
    }

    private Map<String, Object> request(Long foodId, LocalDate date, double grams) {
        return Map.of("foodId", foodId, "date", date.toString(), "mealType", "BREAKFAST", "grams", grams);
    }
}
