package com.calorie.tracker.e2e.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class RegisterPage extends BasePage {

    private static final By FORM = By.cssSelector("form[action='/register']");
    private static final By SUBMIT = By.cssSelector("form[action='/register'] button[type='submit']");

    RegisterPage(WebDriver driver) {
        super(driver, FORM);
    }

    public LoginPage register(String username, String password, int dailyCalorieGoal) {
        fill("username", username);
        fill("password", password);
        fill("dailyCalorieGoal", String.valueOf(dailyCalorieGoal));
        clickAndLeavePage(SUBMIT);
        return new LoginPage(driver);
    }
}
