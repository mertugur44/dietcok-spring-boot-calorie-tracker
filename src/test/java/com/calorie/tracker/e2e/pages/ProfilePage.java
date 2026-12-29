package com.calorie.tracker.e2e.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ProfilePage extends AuthenticatedPage {

    ProfilePage(WebDriver driver) {
        super(driver, By.name("dailyCalorieGoal"));
    }

    public ProfilePage updateCalorieGoal(int dailyCalorieGoal) {
        fill("dailyCalorieGoal", String.valueOf(dailyCalorieGoal));
        clickAndLeavePage(By.cssSelector("form[action='/profile/update-goal'] button[type='submit']"));
        return new ProfilePage(driver);
    }

    public String successMessage() {
        return visible(By.className("success")).getText();
    }
}
