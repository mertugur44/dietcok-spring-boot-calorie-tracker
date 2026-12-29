package com.calorie.tracker.service;

import com.calorie.tracker.entity.User;
import com.calorie.tracker.service.dto.CalendarDay;
import com.calorie.tracker.service.dto.NutritionTotals;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@Tag("unit")
@Tag("service")
class CalendarServiceTest {

    @Mock
    private ConsumptionService consumptionService;

    @InjectMocks
    private CalendarService calendarService;

    private final User user = new User("testuser", "encoded", 2000);

    @ParameterizedTest
    @CsvSource({
            "2027-02, 4, 0, 0",  // Starts on Monday, exactly four weeks.
            "2026-08, 6, 5, 6",  // Starts on Saturday, spans six weeks.
            "2028-02, 5, 1, 5"   // Leap year.
    })
    void shouldPadMonthToWholeWeeks(YearMonth month, int weekCount, int leadingBlanks, int trailingBlanks) {
        when(consumptionService.getTotalsByDate(user, month.atDay(1), month.atEndOfMonth())).thenReturn(Map.of());

        List<List<CalendarDay>> weeks = calendarService.getMonthlyCalendar(user, month);

        assertThat(weeks).hasSize(weekCount).allSatisfy(week -> assertThat(week).hasSize(7));
        List<CalendarDay> cells = weeks.stream().flatMap(List::stream).toList();
        assertThat(cells.subList(0, leadingBlanks)).allMatch(Objects::isNull);
        assertThat(cells.subList(cells.size() - trailingBlanks, cells.size())).allMatch(Objects::isNull);
        assertThat(cells.subList(leadingBlanks, cells.size() - trailingBlanks))
                .extracting(CalendarDay::date)
                .containsExactlyElementsOf(month.atDay(1).datesUntil(month.plusMonths(1).atDay(1)).toList());
    }

    @Test
    void shouldMarkDaysAgainstCalorieGoal() {
        YearMonth month = YearMonth.of(2027, 2);
        LocalDate first = month.atDay(1);
        when(consumptionService.getTotalsByDate(user, month.atDay(1), month.atEndOfMonth())).thenReturn(Map.of(
                first, new NutritionTotals(2000, 0, 0, 0),
                first.plusDays(1), new NutritionTotals(2001, 0, 0, 0)));

        List<CalendarDay> firstWeek = calendarService.getMonthlyCalendar(user, month).get(0);

        assertThat(firstWeek.subList(0, 3)).extracting(CalendarDay::status)
                .containsExactly("under-limit", "over-limit", "no-data");
    }
}
