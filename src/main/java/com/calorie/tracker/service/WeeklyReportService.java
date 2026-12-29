package com.calorie.tracker.service;

import com.calorie.tracker.entity.User;
import com.calorie.tracker.service.dto.BarChart;
import com.calorie.tracker.service.dto.NutritionTotals;
import com.calorie.tracker.service.dto.WeeklyReport;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.ToDoubleFunction;

@Service
public class WeeklyReportService {

    private static final Locale TURKISH = Locale.forLanguageTag("tr-TR");
    private static final DateTimeFormatter SHORT_DAY = DateTimeFormatter.ofPattern("EEE d", TURKISH);
    private static final DateTimeFormatter LONG_DAY = DateTimeFormatter.ofPattern("d MMMM EEEE", TURKISH);

    private final ConsumptionService consumptionService;

    public WeeklyReportService(ConsumptionService consumptionService) {
        this.consumptionService = consumptionService;
    }

    /** Reports the Monday-based week that contains the given date. */
    public WeeklyReport getWeek(User user, LocalDate date) {
        consumptionService.validateYear(date);
        LocalDate start = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate end = start.plusDays(6);

        Map<LocalDate, NutritionTotals> totalsByDate = consumptionService.getTotalsByDate(user, start, end);
        List<WeeklyReport.Day> days = start.datesUntil(end.plusDays(1))
                .map(day -> toDay(user, day, totalsByDate.get(day)))
                .toList();
        // Days without records are left out, otherwise a forgotten day would look like fasting.
        double averageCalories = totalsByDate.values().stream().mapToInt(NutritionTotals::calories).average().orElse(0);

        return new WeeklyReport(start, end, days, (int) Math.round(averageCalories),
                chart("Kalori", "kcal", user.getDailyCalorieGoal(), days, NutritionTotals::calories),
                List.of(chart("Protein", "g", user.getDailyProteinGoal(), days, NutritionTotals::protein),
                        chart("Karbonhidrat", "g", user.getDailyCarbGoal(), days, NutritionTotals::carbs),
                        chart("Yağ", "g", user.getDailyFatGoal(), days, NutritionTotals::fat)));
    }

    private WeeklyReport.Day toDay(User user, LocalDate date, NutritionTotals totals) {
        return new WeeklyReport.Day(date, totals, totals != null && user.exceedsCalorieGoal(totals.calories()));
    }

    private BarChart chart(String title, String unit, Integer goal, List<WeeklyReport.Day> days,
            ToDoubleFunction<NutritionTotals> value) {
        return BarChart.of(title, unit, goal, days.stream()
                .map(day -> new BarChart.Entry(SHORT_DAY.format(day.date()), LONG_DAY.format(day.date()),
                        "/day/" + day.date(), day.totals() == null ? null : value.applyAsDouble(day.totals())))
                .toList());
    }
}
