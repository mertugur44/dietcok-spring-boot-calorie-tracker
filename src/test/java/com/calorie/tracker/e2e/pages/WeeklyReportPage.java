package com.calorie.tracker.e2e.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.time.LocalDate;

public class WeeklyReportPage extends AuthenticatedPage {

    WeeklyReportPage(WebDriver driver) {
        super(driver, By.className("bar-chart"));
    }

    public String averageCalories() {
        return visible(By.id("averageCalories")).getText();
    }

    public int calorieBarCount() {
        return visible(By.className("bar-chart")).findElements(By.className("bar-mark")).size();
    }

    /** Clicks the day's bar in the calorie chart. */
    public DailyViewPage openDay(LocalDate date) {
        clickAndLeavePage(By.cssSelector(".bar-chart a[href='/day/" + date + "'] .bar-mark"));
        return new DailyViewPage(driver);
    }
}
