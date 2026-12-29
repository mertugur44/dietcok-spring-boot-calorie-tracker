package com.calorie.tracker.api;

import com.calorie.tracker.entity.Food;
import com.calorie.tracker.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;

class FoodApiTest extends ApiTestBase {

    @BeforeEach
    void createSoup() {
        foodRepository.save(new Food(null, "Domates Çorbası", 35, 1.0, 5.0, 1.5));
    }

    @Test
    void shouldListFoodsByName() {
        authenticated().when().get("/api/foods")
                .then().statusCode(200)
                .body("name", contains("Domates Çorbası", "Haşlanmış Yumurta"))
                .body("[1].id", equalTo(egg.getId().intValue()))
                .body("[1].calories", equalTo(155))
                .body("[1].protein", equalTo(12.6f));
    }

    @Test
    void shouldHideCustomFoodsOfOtherUsers() {
        saveCustomFood("Benim Böreğim", user);
        saveCustomFood("Komşu Böreği", createUser("other-user"));

        authenticated().queryParam("name", "böre").when().get("/api/foods")
                .then().statusCode(200)
                .body("name", contains("Benim Böreğim"))
                .body("custom", contains(true));
    }

    @ParameterizedTest
    @ValueSource(strings = {"yumurta", "YUMURTA", " Haş "})
    void shouldFilterFoodsByName(String name) {
        authenticated().queryParam("name", name).when().get("/api/foods")
                .then().statusCode(200).body("name", contains("Haşlanmış Yumurta"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"pizza", "%", "' OR '1'='1"})
    void shouldReturnEmptyListWhenNothingMatches(String name) {
        authenticated().queryParam("name", name).when().get("/api/foods")
                .then().statusCode(200).body("", empty());
    }

    private void saveCustomFood(String name, User owner) {
        Food food = new Food(null, name, 280, 8.0, 30.0, 14.0);
        food.setOwner(owner);
        foodRepository.save(food);
    }
}
