package com.calorie.tracker.service.dto;

import java.time.LocalDate;

/** A calendar cell; {@code totals} is null when nothing was recorded on that day. */
public record CalendarDay(LocalDate date, String status, NutritionTotals totals) {
}
