package com.calorie.tracker.service;

import com.calorie.tracker.entity.User;
import com.calorie.tracker.service.dto.CalendarDay;
import com.calorie.tracker.service.dto.NutritionTotals;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class CalendarService {

    private static final int DAYS_PER_WEEK = 7;

    private final ConsumptionService consumptionService;

    public CalendarService(ConsumptionService consumptionService) {
        this.consumptionService = consumptionService;
    }

    /** Returns Monday-based weeks; cells outside the month are null. */
    public List<List<CalendarDay>> getMonthlyCalendar(User user, YearMonth month) {
        Map<LocalDate, NutritionTotals> totalsByDate = consumptionService.getTotalsByDate(user, month.atDay(1),
                month.atEndOfMonth());

        int leadingBlanks = month.atDay(1).getDayOfWeek().getValue() - 1;
        List<CalendarDay> cells = new ArrayList<>(Collections.nCopies(leadingBlanks, null));
        for (int day = 1; day <= month.lengthOfMonth(); day++) {
            LocalDate date = month.atDay(day);
            cells.add(toCalendarDay(user, date, totalsByDate.get(date)));
        }
        while (cells.size() % DAYS_PER_WEEK != 0) {
            cells.add(null);
        }

        List<List<CalendarDay>> weeks = new ArrayList<>();
        for (int start = 0; start < cells.size(); start += DAYS_PER_WEEK) {
            weeks.add(cells.subList(start, start + DAYS_PER_WEEK));
        }
        return weeks;
    }

    private CalendarDay toCalendarDay(User user, LocalDate date, NutritionTotals totals) {
        if (totals == null) {
            return new CalendarDay(date, "no-data", null);
        }
        String status = user.exceedsCalorieGoal(totals.calories()) ? "over-limit" : "under-limit";
        return new CalendarDay(date, status, totals);
    }
}
