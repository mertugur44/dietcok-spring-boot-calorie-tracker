package com.calorie.tracker.api.dto;

import com.calorie.tracker.entity.Consumption;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/** Only presence is checked here; {@code ConsumptionService} owns the rules shared with the web pages. */
public record CreateConsumptionRequest(
        @NotNull(message = "Besin seçilmelidir.") Long foodId,
        @NotNull(message = "Tarih gereklidir.") LocalDate date,
        @NotNull(message = "Öğün tipi seçilmelidir.") Consumption.MealType mealType,
        @NotNull(message = "Miktar gereklidir.") Double grams) {

    private static final double GRAMS_PER_AMOUNT = 100.0;

    public double amount() {
        return grams / GRAMS_PER_AMOUNT;
    }
}
