package com.calorie.tracker.service;

import com.calorie.tracker.entity.Consumption;
import com.calorie.tracker.entity.Food;
import com.calorie.tracker.entity.User;
import com.calorie.tracker.repository.ConsumptionRepository;
import com.calorie.tracker.service.dto.DailySummary;
import com.calorie.tracker.service.dto.MealSummary;
import com.calorie.tracker.service.dto.NutritionTotals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@Tag("unit")
@Tag("service")
class ConsumptionServiceTest {

    @Mock
    private ConsumptionRepository consumptionRepository;

    @Mock
    private UserService userService;

    @Mock
    private FoodService foodService;

    @InjectMocks
    private ConsumptionService consumptionService;

    private User user;
    private Food food;
    private LocalDate today;

    @BeforeEach
    void setUp() {
        user = new User("testuser", "encoded", 2000);
        user.setId(1L);
        food = new Food(1L, "Yumurta", 155, 12.6, 1.1, 10.6);
        today = LocalDate.now();
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.1, 150, 5000})
    void shouldAddConsumption(double grams) {
        when(userService.findByUsername("testuser")).thenReturn(user);
        when(foodService.getVisibleFood(user, 1L)).thenReturn(food);

        consumptionService.addConsumption("testuser", 1L, today, Consumption.MealType.BREAKFAST, grams);

        verify(consumptionRepository).save(any(Consumption.class));
    }

    @Test
    void shouldRejectFutureConsumptionDate() {
        assertThrows(IllegalArgumentException.class,
                () -> consumptionService.addConsumption("testuser", 1L, today.plusDays(1),
                        Consumption.MealType.BREAKFAST, 1.0));
        verifyNoInteractions(userService, foodService, consumptionRepository);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(doubles = {-1.0, 0.0, 0.09, 5000.1, 1e300, Double.NaN, Double.POSITIVE_INFINITY})
    void shouldRejectGramsOutsideAllowedRange(Double grams) {
        assertThrows(IllegalArgumentException.class,
                () -> consumptionService.addConsumption("testuser", 1L, today,
                        Consumption.MealType.BREAKFAST, grams));
        verifyNoInteractions(userService, foodService, consumptionRepository);
    }

    @Test
    void shouldUpdateFoodMealAndGrams() {
        Food rice = new Food(2L, "Pirinç", 130, 2.7, 28.0, 0.3);
        Consumption consumption = consumption(10L, user, food, 1.0);
        when(consumptionRepository.findWithFoodAndUserById(10L)).thenReturn(Optional.of(consumption));
        when(foodService.getVisibleFood(user, 2L)).thenReturn(rice);

        consumptionService.updateConsumption("testuser", 10L, 2L, Consumption.MealType.DINNER, 250.0);

        assertEquals(rice, consumption.getFood());
        assertEquals(Consumption.MealType.DINNER, consumption.getMealType());
        assertEquals(250.0, consumption.getGrams());
        assertEquals(325, consumption.getCalories());
        assertEquals(today, consumption.getDate());
        verify(consumptionRepository).save(consumption);
    }

    @Test
    void shouldRejectUpdatingAnotherUsersConsumption() {
        Consumption consumption = consumption(10L, new User("other", "encoded", 2000), food, 1.0);
        when(consumptionRepository.findWithFoodAndUserById(10L)).thenReturn(Optional.of(consumption));

        assertThrows(AccessDeniedException.class, () -> consumptionService.updateConsumption("testuser", 10L, 1L,
                Consumption.MealType.DINNER, 250.0));
        verify(consumptionRepository, never()).save(any(Consumption.class));
    }

    @Test
    void shouldDeleteOwnConsumption() {
        Consumption consumption = consumption(10L, user, food, 1.0);
        when(consumptionRepository.findWithFoodAndUserById(10L)).thenReturn(Optional.of(consumption));

        consumptionService.deleteConsumption("testuser", 10L);

        verify(consumptionRepository).delete(consumption);
    }

    @Test
    void shouldRejectDeletingAnotherUsersConsumption() {
        User otherUser = new User("other", "encoded", 2000);
        Consumption consumption = consumption(10L, otherUser, food, 1.0);
        when(consumptionRepository.findWithFoodAndUserById(10L)).thenReturn(Optional.of(consumption));

        assertThrows(AccessDeniedException.class,
                () -> consumptionService.deleteConsumption("testuser", 10L));
        verify(consumptionRepository, never()).delete(any(Consumption.class));
    }

    @Test
    void shouldSummarizeDailyTotalsPerMeal() {
        Consumption eggs = consumption(1L, user, food, 2.0);
        Food rice = new Food(2L, "Pirinç", 130, 2.7, 28.0, 0.3);
        Consumption riceAtDinner = consumption(2L, user, rice, 1.0);
        riceAtDinner.setMealType(Consumption.MealType.DINNER);
        when(consumptionRepository.findByUserAndDate(user, today)).thenReturn(List.of(riceAtDinner, eggs));

        DailySummary summary = consumptionService.getDailySummary(user, today);

        assertEquals(440, summary.totals().calories());
        assertEquals(27.9, summary.totals().protein(), 0.001);
        assertEquals(30.2, summary.totals().carbs(), 0.001);
        assertEquals(21.5, summary.totals().fat(), 0.001);
        assertEquals(List.of(
                new MealSummary(Consumption.MealType.BREAKFAST, List.of(eggs), 310),
                new MealSummary(Consumption.MealType.LUNCH, List.of(), 0),
                new MealSummary(Consumption.MealType.DINNER, List.of(riceAtDinner), 130),
                new MealSummary(Consumption.MealType.SNACK, List.of(), 0)), summary.meals());
    }

    @ParameterizedTest
    @CsvSource({"309, true", "310, false", "311, false", ", false"})
    void shouldBeOverLimitOnlyAboveCalorieGoal(Integer goal, boolean expected) {
        user.setDailyCalorieGoal(goal);
        when(consumptionRepository.findByUserAndDate(user, today))
                .thenReturn(List.of(consumption(1L, user, food, 2.0)));

        assertEquals(expected, consumptionService.getDailySummary(user, today).overLimit());
    }

    @Test
    void shouldTreatMissingNutritionValuesAsZero() {
        Food unknown = new Food(3L, "Bilinmeyen", null, null, null, null);
        when(consumptionRepository.findByUserAndDate(user, today))
                .thenReturn(List.of(consumption(1L, user, unknown, 2.0)));

        assertEquals(NutritionTotals.ZERO, consumptionService.getDailySummary(user, today).totals());
    }

    @Test
    void shouldSumTotalsPerDay() {
        when(consumptionRepository.findByUserAndDateBetween(user, today.minusDays(6), today))
                .thenReturn(List.of(consumption(1L, user, food, 2.0), consumption(2L, user, food, 1.0)));

        Map<LocalDate, NutritionTotals> totals = consumptionService.getTotalsByDate(user, today.minusDays(6), today);

        assertEquals(465, totals.get(today).calories());
        assertEquals(37.8, totals.get(today).protein(), 0.001);
    }

    private Consumption consumption(Long id, User owner, Food consumedFood, double grams) {
        return new Consumption(id, owner, consumedFood, today, Consumption.MealType.BREAKFAST, grams);
    }
}
