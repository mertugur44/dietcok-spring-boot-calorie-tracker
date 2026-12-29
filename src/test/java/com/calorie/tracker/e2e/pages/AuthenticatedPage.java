package com.calorie.tracker.e2e.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Navigation shared by every page behind the login. */
abstract class AuthenticatedPage extends BasePage {

    protected AuthenticatedPage(WebDriver driver, By marker) {
        super(driver, marker);
    }

    public DashboardPage goToDashboard() {
        clickAndLeavePage(By.linkText("Ana Sayfa"));
        return new DashboardPage(driver);
    }

    public ProfilePage goToProfile() {
        clickAndLeavePage(By.linkText("Profil"));
        return new ProfilePage(driver);
    }

    public FoodsPage goToFoods() {
        clickAndLeavePage(By.linkText("Besinlerim"));
        return new FoodsPage(driver);
    }

    public WeeklyReportPage goToWeeklyReport() {
        clickAndLeavePage(By.linkText("Haftalık"));
        return new WeeklyReportPage(driver);
    }

    public LoginPage logout() {
        clickAndLeavePage(By.className("btn-logout"));
        return new LoginPage(driver);
    }
}
