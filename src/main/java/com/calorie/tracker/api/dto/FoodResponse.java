package com.calorie.tracker.api.dto;

import com.calorie.tracker.entity.Food;

/** Nutritional values are per 100 g; {@code custom} marks foods added by the user. */
public record FoodResponse(Long id, String name, Integer calories, Double protein, Double carbs, Double fat,
        boolean custom) {

    public static FoodResponse from(Food food) {
        return new FoodResponse(food.getId(), food.getName(), food.getCalories(), food.getProtein(), food.getCarbs(),
                food.getFat(), food.getOwner() != null);
    }
}
