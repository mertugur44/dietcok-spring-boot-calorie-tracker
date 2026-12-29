package com.calorie.tracker.service;

import com.calorie.tracker.entity.User;
import com.calorie.tracker.service.dto.BarChart;
import com.calorie.tracker.service.dto.NutritionTotals;
import com.calorie.tracker.service.dto.WeeklyReport;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@Tag("unit")
@Tag("service")
class WeeklyReportServiceTest {

    private static final LocalDate MONDAY = LocalDate.of(2025, 12, 29);
    private static final LocalDate SUNDAY = LocalDate.of(2026, 1, 4);

    @Mock
    private ConsumptionService consumptionService;

    @InjectMocks
    private WeeklyReportService weeklyReportService;

    private final User user = new User("testuser", "encoded", 2000);

    @ParameterizedTest
    @ValueSource(strings = {"2025-12-29", "2026-01-01", "2026-01-04"})
    void shouldCoverMondayToSundayAcrossYears(LocalDate date) {
        WeeklyReport report = weeklyReportService.getWeek(user, date);

        assertThat(report.start()).isEqualTo(MONDAY);
        assertThat(report.end()).isEqualTo(SUNDAY);
        assertThat(report.days()).extracting(WeeklyReport.Day::date)
                .containsExactlyElementsOf(MONDAY.datesUntil(SUNDAY.plusDays(1)).toList());
    }

    @Test
    void shouldAverageOnlyRecordedDays() {
        when(consumptionService.getTotalsByDate(user, MONDAY, SUNDAY)).thenReturn(Map.of(
                MONDAY, new NutritionTotals(1000, 50, 100, 20),
                SUNDAY, new NutritionTotals(2501, 80, 300, 90)));

        WeeklyReport report = weeklyReportService.getWeek(user, MONDAY);

        assertThat(report.averageCalories()).isEqualTo(1751);
        assertThat(report.recordedDays()).isEqualTo(2);
        assertThat(report.daysOverLimit()).isEqualTo(1);
        assertThat(report.calorieChart().bars()).extracting(BarChart.Bar::value)
                .containsExactly(1000.0, null, null, null, null, null, 2501.0);
        assertThat(report.calorieChart().bars().get(0).label()).isEqualTo("Pzt 29");
        assertThat(report.macroCharts()).extracting(BarChart::title).containsExactly("Protein", "Karbonhidrat", "Yağ");
    }

    @Test
    void shouldHandleWeekWithoutRecords() {
        WeeklyReport report = weeklyReportService.getWeek(user, MONDAY);

        assertThat(report.averageCalories()).isZero();
        assertThat(report.recordedDays()).isZero();
    }
}
