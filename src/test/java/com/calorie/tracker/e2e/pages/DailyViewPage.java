package com.calorie.tracker.e2e.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

public class DailyViewPage extends AuthenticatedPage {

    DailyViewPage(WebDriver driver) {
        super(driver, By.className("summary-card"));
    }

    public DailyViewPage addFood(String mealLabel, String foodName, String amount) {
        new Select(visible(By.name("mealType"))).selectByContainsVisibleText(mealLabel);
        chooseFood(foodName);
        fill("amount", amount);
        clickAndLeavePage(By.className("btn-add"));
        return new DailyViewPage(driver);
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

    /** Uses the searchable Select2 list the way a user does. */
    private void chooseFood(String foodName) {
        clickable(By.className("select2-selection")).click();
        visible(By.className("select2-search__field")).sendKeys(foodName);
        clickable(By.xpath("//li[contains(@class, 'select2-results__option')][starts-with(., '" + foodName + "')]"))
                .click();
    }
}
