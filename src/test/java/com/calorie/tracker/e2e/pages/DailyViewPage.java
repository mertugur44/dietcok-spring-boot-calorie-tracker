package com.calorie.tracker.e2e.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public class DailyViewPage extends AuthenticatedPage {

    DailyViewPage(WebDriver driver) {
        super(driver, By.className("summary-card"));
    }

    public DailyViewPage addFood(String mealLabel, String foodName, String grams) {
        ConsumptionForm form = new ConsumptionForm(this);
        form.chooseMeal(mealLabel);
        form.chooseFood(foodName);
        form.enterGrams(grams);
        form.submit();
        return new DailyViewPage(driver);
    }

    public EditConsumptionPage editFood(String foodName) {
        clickAndLeavePage(By.xpath("//tr[td[1][text()='" + foodName + "']]//a[@class='edit-link']"));
        return new EditConsumptionPage(driver);
    }

    public DailyViewPage deleteFood(String foodName) {
        clickAndLeavePage(By.xpath("//tr[td[1][text()='" + foodName + "']]//button[contains(@class, 'delete-btn')]"));
        return new DailyViewPage(driver);
    }

    public int totalCalories() {
        return Integer.parseInt(visible(By.className("summary-stat-big")).getText());
    }

    public List<String> foodsInMeal(String mealLabel) {
        By rows = By.xpath("//div[@class='meal-card'][.//h3[contains(., '" + mealLabel + "')]]//tbody/tr/td[1]");
        return driver.findElements(rows).stream().map(WebElement::getText).toList();
    }

    public String goalStatus() {
        return visible(By.xpath("//div[contains(@class, 'summary-card')]/div[last()]/div[last()]")).getText();
    }

    public String successMessage() {
        return visible(By.className("success")).getText();
    }
}
