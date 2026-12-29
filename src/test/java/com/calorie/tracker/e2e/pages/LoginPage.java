package com.calorie.tracker.e2e.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    private static final By FORM = By.cssSelector("form[action='/login']");
    private static final By SUBMIT = By.cssSelector("form[action='/login'] button[type='submit']");

    public LoginPage(WebDriver driver) {
        super(driver, FORM);
    }

    public static LoginPage open(WebDriver driver, String baseUrl) {
        driver.get(baseUrl + "/login");
        return new LoginPage(driver);
    }

    public DashboardPage loginAs(String username, String password) {
        submitCredentials(username, password);
        return new DashboardPage(driver);
    }

    public LoginPage loginExpectingFailure(String username, String password) {
        submitCredentials(username, password);
        return new LoginPage(driver);
    }

    public RegisterPage goToRegister() {
        clickAndLeavePage(By.linkText("Kayıt Ol"));
        return new RegisterPage(driver);
    }

    public String errorMessage() {
        return visible(By.className("error")).getText();
    }

    public String successMessage() {
        return visible(By.className("success")).getText();
    }

    private void submitCredentials(String username, String password) {
        fill("username", username);
        fill("password", password);
        clickAndLeavePage(SUBMIT);
    }
}
