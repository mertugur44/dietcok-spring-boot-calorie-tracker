package com.calorie.tracker.service.dto;

import com.calorie.tracker.entity.Consumption;

import java.util.List;

public record MealSummary(Consumption.MealType type, List<Consumption> consumptions, int calories) {
}
