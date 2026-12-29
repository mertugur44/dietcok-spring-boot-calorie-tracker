package com.calorie.tracker.service.dto;

import java.time.LocalDate;
import java.util.List;

public record WeeklyReport(LocalDate start, LocalDate end, List<Day> days, int averageCalories,
        BarChart calorieChart, List<BarChart> macroCharts) {

    /** {@code totals} is null when nothing was recorded on that day. */
    public record Day(LocalDate date, NutritionTotals totals, boolean overLimit) {
    }

    public long recordedDays() {
        return days.stream().filter(day -> day.totals() != null).count();
    }

    public long daysOverLimit() {
        return days.stream().filter(Day::overLimit).count();
    }
}
