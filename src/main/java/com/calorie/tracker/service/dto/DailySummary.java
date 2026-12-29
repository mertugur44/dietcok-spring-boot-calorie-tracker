package com.calorie.tracker.service.dto;

import java.time.LocalDate;
import java.util.List;

public record DailySummary(LocalDate date, List<MealSummary> meals, NutritionTotals totals, boolean overLimit) {
}
