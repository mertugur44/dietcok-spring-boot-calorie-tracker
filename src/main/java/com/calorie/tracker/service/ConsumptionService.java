package com.calorie.tracker.service;

import com.calorie.tracker.entity.Consumption;
import com.calorie.tracker.entity.User;
import com.calorie.tracker.exception.InvalidInputException;
import com.calorie.tracker.exception.ResourceNotFoundException;
import com.calorie.tracker.repository.ConsumptionRepository;
import com.calorie.tracker.service.dto.DailySummary;
import com.calorie.tracker.service.dto.MealSummary;
import com.calorie.tracker.service.dto.NutritionTotals;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ConsumptionService {

    public static final int MIN_YEAR = 1900;
    public static final int MAX_YEAR = 2100;

    private static final double MIN_GRAMS = 0.1;
    private static final double MAX_GRAMS = 5000;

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
    public Consumption addConsumption(String username, Long foodId, LocalDate date, Consumption.MealType mealType,
            Double grams) {
        validateRecordDate(date);
        validateMealAndGrams(mealType, grams);

        User user = userService.findByUsername(username);
        Consumption consumption = new Consumption();
        consumption.setUser(user);
        consumption.setDate(date);
        consumption.setFood(foodService.getVisibleFood(user, foodId));
        consumption.setMealType(mealType);
        consumption.setGrams(grams);

        return consumptionRepository.save(consumption);
    }

    @Transactional
    public Consumption updateConsumption(String username, Long id, Long foodId, Consumption.MealType mealType,
            Double grams) {
        validateMealAndGrams(mealType, grams);

        Consumption consumption = getOwnConsumption(username, id);
        consumption.setFood(foodService.getVisibleFood(consumption.getUser(), foodId));
        consumption.setMealType(mealType);
        consumption.setGrams(grams);

        return consumptionRepository.save(consumption);
    }

    @Transactional
    public void deleteConsumption(String username, Long id) {
        consumptionRepository.delete(getOwnConsumption(username, id));
    }

    public Consumption getOwnConsumption(String username, Long id) {
        Consumption consumption = consumptionRepository.findWithFoodAndUserById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tüketim kaydı bulunamadı."));

        if (!consumption.getUser().getUsername().equals(username)) {
            throw new AccessDeniedException("Bu kayıt üzerinde işlem yapma yetkiniz yok.");
        }
        return consumption;
    }

    public DailySummary getDailySummary(User user, LocalDate date) {
        validateYear(date);

        List<Consumption> consumptions = consumptionRepository.findByUserAndDate(user, date);
        Map<Consumption.MealType, List<Consumption>> byMeal = consumptions.stream()
                .collect(Collectors.groupingBy(Consumption::getMealType));

        List<MealSummary> meals = Arrays.stream(Consumption.MealType.values())
                .map(type -> toMealSummary(type, byMeal.getOrDefault(type, List.of())))
                .toList();
        NutritionTotals totals = NutritionTotals.of(consumptions);

        return new DailySummary(date, meals, totals, user.exceedsCalorieGoal(totals.calories()));
    }

    /** Days without any record are absent from the result. */
    public Map<LocalDate, NutritionTotals> getTotalsByDate(User user, LocalDate from, LocalDate to) {
        return consumptionRepository.findByUserAndDateBetween(user, from, to).stream()
                .collect(Collectors.toMap(Consumption::getDate, NutritionTotals::of, NutritionTotals::plus));
    }

    private MealSummary toMealSummary(Consumption.MealType type, List<Consumption> consumptions) {
        return new MealSummary(type, consumptions, NutritionTotals.of(consumptions).calories());
    }

    public void validateYear(LocalDate date) {
        if (date.getYear() < MIN_YEAR || date.getYear() > MAX_YEAR) {
            throw new InvalidInputException("Tarih " + MIN_YEAR + "-" + MAX_YEAR + " yılları arasında olmalıdır.");
        }
    }

    private void validateRecordDate(LocalDate date) {
        if (date == null || date.isAfter(LocalDate.now())) {
            throw new InvalidInputException("Gelecek tarih için tüketim kaydı eklenemez.");
        }
        validateYear(date);
    }

    private void validateMealAndGrams(Consumption.MealType mealType, Double grams) {
        if (mealType == null) {
            throw new InvalidInputException("Öğün tipi seçilmelidir.");
        }

        // Written so that NaN is rejected too.
        if (grams == null || !(grams >= MIN_GRAMS && grams <= MAX_GRAMS)) {
            throw new InvalidInputException("Miktar 0,1-5000 gram arasında olmalıdır.");
        }
    }
}
