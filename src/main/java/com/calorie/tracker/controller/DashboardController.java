package com.calorie.tracker.controller;

import com.calorie.tracker.entity.Consumption;
import com.calorie.tracker.entity.User;
import com.calorie.tracker.service.CalendarService;
import com.calorie.tracker.service.ConsumptionService;
import com.calorie.tracker.service.FoodService;
import com.calorie.tracker.service.UserService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Locale;

@Controller
public class DashboardController {

    private static final Locale TURKISH = Locale.forLanguageTag("tr-TR");

    private final ConsumptionService consumptionService;
    private final CalendarService calendarService;
    private final FoodService foodService;
    private final UserService userService;

    public DashboardController(ConsumptionService consumptionService, CalendarService calendarService,
            FoodService foodService, UserService userService) {
        this.consumptionService = consumptionService;
        this.calendarService = calendarService;
        this.foodService = foodService;
        this.userService = userService;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(required = false) @Min(ConsumptionService.MIN_YEAR) @Max(ConsumptionService.MAX_YEAR) Integer year,
            @RequestParam(required = false) @Min(1) @Max(12) Integer month,
            Model model) {
        User user = userService.findByUsername(userDetails.getUsername());

        YearMonth now = YearMonth.now();
        YearMonth yearMonth = YearMonth.of(year != null ? year : now.getYear(),
                month != null ? month : now.getMonthValue());

        model.addAttribute("username", user.getUsername());
        model.addAttribute("user", user);
        model.addAttribute("weeks", calendarService.getMonthlyCalendar(user, yearMonth));
        model.addAttribute("currentMonthName",
                yearMonth.getMonth().getDisplayName(TextStyle.FULL, TURKISH).toUpperCase(TURKISH));
        model.addAttribute("currentYear", yearMonth.getYear());
        model.addAttribute("previousMonth", yearMonth.minusMonths(1));
        model.addAttribute("nextMonth", yearMonth.plusMonths(1));

        return "dashboard";
    }

    @GetMapping("/day/{date}")
    public String dailyView(@PathVariable @DateTimeFormat(iso = ISO.DATE) LocalDate date,
            @AuthenticationPrincipal UserDetails userDetails,
            Model model) {
        User user = userService.findByUsername(userDetails.getUsername());

        model.addAttribute("summary", consumptionService.getDailySummary(user, date));
        model.addAttribute("foods", foodService.getAllFoods());

        return "daily-view";
    }

    @PostMapping("/consumption/add")
    public String addConsumption(@RequestParam @DateTimeFormat(iso = ISO.DATE) LocalDate date,
            @RequestParam Long foodId,
            @RequestParam Consumption.MealType mealType,
            @RequestParam Double amount,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {
        try {
            consumptionService.addConsumption(userDetails.getUsername(), foodId, date, mealType, amount);
            redirectAttributes.addFlashAttribute("success", "Besin kaydı eklendi.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/day/" + date;
    }

    @PostMapping("/consumption/{id}/delete")
    public String deleteConsumption(@PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = ISO.DATE) LocalDate date,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {
        try {
            consumptionService.deleteConsumption(userDetails.getUsername(), id);
            redirectAttributes.addFlashAttribute("success", "Besin kaydı silindi.");
        } catch (IllegalArgumentException | AccessDeniedException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/day/" + date;
    }
}
