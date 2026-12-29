package com.calorie.tracker.api.dto;

import com.calorie.tracker.entity.Consumption;
import com.calorie.tracker.service.dto.DailySummary;
import com.calorie.tracker.service.dto.MealSummary;
import com.calorie.tracker.service.dto.NutritionTotals;

import java.time.LocalDate;
import java.util.List;

public record DailySummaryResponse(LocalDate date, Integer calorieGoal, boolean overLimit, Totals totals,
        List<Meal> meals) {

    public static DailySummaryResponse from(DailySummary summary, Integer calorieGoal) {
        return new DailySummaryResponse(summary.date(), calorieGoal, summary.overLimit(),
                Totals.from(summary.totals()), summary.meals().stream().map(Meal::from).toList());
    }

    public record Totals(int calories, double protein, double carbs, double fat) {

        private static Totals from(NutritionTotals totals) {
            return new Totals(totals.calories(), Rounding.toOneDecimal(totals.protein()),
                    Rounding.toOneDecimal(totals.carbs()), Rounding.toOneDecimal(totals.fat()));
        }
    }

    public record Meal(Consumption.MealType type, int calories, List<ConsumptionResponse> consumptions) {

        private static Meal from(MealSummary meal) {
            return new Meal(meal.type(), meal.calories(),
                    meal.consumptions().stream().map(ConsumptionResponse::from).toList());
        }
    }
}
