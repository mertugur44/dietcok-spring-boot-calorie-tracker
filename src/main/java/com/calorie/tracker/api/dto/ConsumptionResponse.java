package com.calorie.tracker.api.dto;

import com.calorie.tracker.entity.Consumption;

import java.time.LocalDate;

public record ConsumptionResponse(Long id, Long foodId, String foodName, LocalDate date,
        Consumption.MealType mealType, double grams, int calories) {

    private static final int GRAMS_PER_AMOUNT = 100;

    public static ConsumptionResponse from(Consumption consumption) {
        return new ConsumptionResponse(consumption.getId(), consumption.getFood().getId(),
                consumption.getFood().getName(), consumption.getDate(), consumption.getMealType(),
                Rounding.toOneDecimal(consumption.getAmount() * GRAMS_PER_AMOUNT), consumption.getCalories());
    }
}
