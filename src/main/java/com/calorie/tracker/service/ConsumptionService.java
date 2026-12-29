package com.calorie.tracker.service;

import com.calorie.tracker.entity.Consumption;
import com.calorie.tracker.entity.Food;
import com.calorie.tracker.entity.User;
import com.calorie.tracker.repository.ConsumptionRepository;
import com.calorie.tracker.service.dto.DailySummary;
import com.calorie.tracker.service.dto.MealSummary;
import com.calorie.tracker.service.dto.NutritionTotals;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ConsumptionService {

    private static final double MAX_AMOUNT = 50.0; // In units of 100 g.

    private final ConsumptionRepository consumptionRepository;
    private final UserService userService;
    private final FoodService foodService;

    public ConsumptionService(ConsumptionRepository consumptionRepository, UserService userService,
            FoodService foodService) {
        this.consumptionRepository = consumptionRepository;
        this.userService = userService;
        this.foodService = foodService;
    }

    @Transactional
    public void addConsumption(String username, Long foodId, LocalDate date, Consumption.MealType mealType,
            Double amount) {
        validateConsumptionInput(date, mealType, amount);

        User user = userService.findByUsername(username);
        Food food = foodService.getFoodById(foodId);

        Consumption consumption = new Consumption();
        consumption.setUser(user);
        consumption.setFood(food);
        consumption.setDate(date);
        consumption.setMealType(mealType);
        consumption.setAmount(amount);

        consumptionRepository.save(consumption);
    }

    @Transactional
    public void deleteConsumption(String username, Long id) {
        Consumption consumption = consumptionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tüketim kaydı bulunamadı."));

        if (!consumption.getUser().getUsername().equals(username)) {
            throw new AccessDeniedException("Bu kayıt üzerinde işlem yapma yetkiniz yok.");
        }

        consumptionRepository.delete(consumption);
    }

    public DailySummary getDailySummary(User user, LocalDate date) {
        List<Consumption> consumptions = consumptionRepository.findByUserAndDate(user, date);
        Map<Consumption.MealType, List<Consumption>> byMeal = consumptions.stream()
                .collect(Collectors.groupingBy(Consumption::getMealType));

        List<MealSummary> meals = Arrays.stream(Consumption.MealType.values())
                .map(type -> toMealSummary(type, byMeal.getOrDefault(type, List.of())))
                .toList();
        NutritionTotals totals = NutritionTotals.of(consumptions);

        return new DailySummary(date, meals, totals, user.exceedsCalorieGoal(totals.calories()));
    }

    public Map<LocalDate, NutritionTotals> getMonthlyTotals(User user, YearMonth month) {
        return consumptionRepository.findByUserAndDateBetween(user, month.atDay(1), month.atEndOfMonth()).stream()
                .collect(Collectors.toMap(Consumption::getDate, NutritionTotals::of, NutritionTotals::plus));
    }

    private MealSummary toMealSummary(Consumption.MealType type, List<Consumption> consumptions) {
        return new MealSummary(type, consumptions, NutritionTotals.of(consumptions).calories());
    }

    private void validateConsumptionInput(LocalDate date, Consumption.MealType mealType, Double amount) {
        if (date == null || date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Gelecek tarih için tüketim kaydı eklenemez.");
        }

        if (mealType == null) {
            throw new IllegalArgumentException("Öğün tipi seçilmelidir.");
        }

        if (amount == null || !Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("Miktar 0'dan büyük olmalıdır.");
        }

        if (amount > MAX_AMOUNT) {
            throw new IllegalArgumentException("Miktar en fazla 50 x 100g (5 kg) olabilir.");
        }
    }
}
