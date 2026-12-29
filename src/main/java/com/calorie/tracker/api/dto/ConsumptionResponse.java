package com.calorie.tracker.api.dto;

import com.calorie.tracker.entity.Consumption;

import java.time.LocalDate;

public record ConsumptionResponse(Long id, Long foodId, String foodName, LocalDate date,
        Consumption.MealType mealType, double grams, int calories) {

    public static ConsumptionResponse from(Consumption consumption) {
        return new ConsumptionResponse(consumption.getId(), consumption.getFood().getId(),
                consumption.getFood().getName(), consumption.getDate(), consumption.getMealType(),
                consumption.getGrams(), consumption.getCalories());
    }
}
