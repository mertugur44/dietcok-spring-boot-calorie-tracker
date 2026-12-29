package com.calorie.tracker.service.dto;

import com.calorie.tracker.entity.Consumption;

import java.util.Collection;

public record NutritionTotals(int calories, double protein, double carbs, double fat) {

    public static final NutritionTotals ZERO = new NutritionTotals(0, 0.0, 0.0, 0.0);

    public static NutritionTotals of(Consumption consumption) {
        return new NutritionTotals(consumption.getCalories(), consumption.getProtein(), consumption.getCarbs(),
                consumption.getFat());
    }

    public static NutritionTotals of(Collection<Consumption> consumptions) {
        return consumptions.stream().map(NutritionTotals::of).reduce(ZERO, NutritionTotals::plus);
    }

    public NutritionTotals plus(NutritionTotals other) {
        return new NutritionTotals(calories + other.calories, protein + other.protein, carbs + other.carbs,
                fat + other.fat);
    }
}
