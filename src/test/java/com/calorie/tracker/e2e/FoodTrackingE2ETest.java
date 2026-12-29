package com.calorie.tracker.e2e;

import com.calorie.tracker.e2e.pages.DailyViewPage;
import com.calorie.tracker.e2e.pages.DashboardPage;
import com.calorie.tracker.e2e.pages.FoodsPage;
import com.calorie.tracker.e2e.pages.WeeklyReportPage;
import com.calorie.tracker.entity.Consumption;
import com.calorie.tracker.entity.Food;
import com.calorie.tracker.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@EnabledIfSystemProperty(named = "e2e", matches = "true")
class FoodTrackingE2ETest extends E2ETestBase {

    private static final String USERNAME = "e2e-user";
    private static final String LUNCH = "Öğle Yemeği";

    private final LocalDate today = LocalDate.now();

    private User user;
    private Food rice;

    @BeforeEach
    void createData() {
        user = createUser(USERNAME);
        rice = foodRepository.save(new Food(null, "Pilav", 500, 10.0, 100.0, 5.0));
        foodRepository.save(new Food(null, "Elma", 52, 0.3, 13.8, 0.2));
    }

    @Test
    void shouldAddSearchedFoodToChosenMeal() {
        DailyViewPage day = login().openDay(today).addFood(LUNCH, "Pilav", "200");

        assertThat(day.successMessage()).isEqualTo("Besin kaydı eklendi.");
        assertThat(day.foodsInMeal(LUNCH)).containsExactly("Pilav");
        assertThat(day.foodsInMeal("Kahvaltı")).isEmpty();
        assertThat(day.totalCalories()).isEqualTo(1000);
    }

    @Test
    void shouldRecordOwnFood() {
        FoodsPage foods = login().goToFoods().addFood("Ev Böreği", "280", "8.5", "30", "14");
        assertThat(foods.successMessage()).isEqualTo("Besin eklendi.");

        DailyViewPage day = foods.goToDashboard().openDay(today).addFood(LUNCH, "Ev Böreği", "150");

        assertThat(day.foodsInMeal(LUNCH)).containsExactly("Ev Böreği");
        assertThat(day.totalCalories()).isEqualTo(420);
    }

    @Test
    void shouldEditMealAndGrams() {
        recordRiceForLunch();

        DailyViewPage day = login().openDay(today).editFood("Pilav").save("Akşam Yemeği", "50");

        assertThat(day.successMessage()).isEqualTo("Besin kaydı güncellendi.");
        assertThat(day.foodsInMeal(LUNCH)).isEmpty();
        assertThat(day.foodsInMeal("Akşam Yemeği")).containsExactly("Pilav");
        assertThat(day.totalCalories()).isEqualTo(250);
    }

    @Test
    void shouldOpenDayFromWeeklyChart() {
        recordRiceForLunch();

        WeeklyReportPage report = login().goToWeeklyReport();
        assertThat(report.averageCalories()).isEqualTo("1000 kcal");
        assertThat(report.calorieBarCount()).isEqualTo(1);

        assertThat(report.openDay(today).totalCalories()).isEqualTo(1000);
    }

    @Test
    void shouldDeleteFood() {
        recordRiceForLunch();

        DailyViewPage day = login().openDay(today).deleteFood("Pilav");

        assertThat(day.successMessage()).isEqualTo("Besin kaydı silindi.");
        assertThat(day.foodsInMeal(LUNCH)).isEmpty();
        assertThat(day.totalCalories()).isZero();
    }

    @Test
    void shouldReflectLoweredCalorieGoal() {
        recordRiceForLunch();
        DashboardPage dashboard = login();
        assertThat(dashboard.isOverLimit(today)).isFalse();

        dashboard = dashboard.goToProfile().updateCalorieGoal(999).goToDashboard();

        assertThat(dashboard.isOverLimit(today)).isTrue();
        assertThat(dashboard.openDay(today).goalStatus()).isEqualTo("Hedef Aşıldı");
    }

    private DashboardPage login() {
        return openLoginPage().loginAs(USERNAME, PASSWORD);
    }

    private void recordRiceForLunch() {
        consumptionRepository.save(new Consumption(null, user, rice, today, Consumption.MealType.LUNCH, 2.0));
    }
}
