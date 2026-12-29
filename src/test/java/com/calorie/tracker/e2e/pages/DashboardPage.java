package com.calorie.tracker.e2e.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.time.LocalDate;

public class DashboardPage extends AuthenticatedPage {

    DashboardPage(WebDriver driver) {
        super(driver, By.className("calendar-table"));
    }

    public String welcomeMessage() {
        return visible(By.xpath("//p[contains(., 'Hoş geldin')]")).getText();
    }

    public DailyViewPage openDay(LocalDate date) {
        clickAndLeavePage(dayLink(date));
        return new DailyViewPage(driver);
    }

    public boolean isOverLimit(LocalDate date) {
        String cellClasses = visible(dayLink(date)).findElement(By.xpath("./parent::td")).getDomAttribute("class");
        return cellClasses.contains("over-limit");
    }

    private By dayLink(LocalDate date) {
        return By.cssSelector("a[href='/day/" + date + "']");
    }
}
