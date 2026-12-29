package com.calorie.tracker.api.dto;

import com.calorie.tracker.entity.Food;

/** Nutritional values are per 100 g. */
public record FoodResponse(Long id, String name, Integer calories, Double protein, Double carbs, Double fat) {

    public static FoodResponse from(Food food) {
        return new FoodResponse(food.getId(), food.getName(), food.getCalories(), food.getProtein(), food.getCarbs(),
                food.getFat());
    }
}
