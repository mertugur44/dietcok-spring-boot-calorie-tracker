package com.calorie.tracker.e2e.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class FoodsPage extends AuthenticatedPage {

    FoodsPage(WebDriver driver) {
        super(driver, By.cssSelector("form[action='/foods']"));
    }

    public FoodsPage addFood(String name, String calories, String protein, String carbs, String fat) {
        fill("name", name);
        fill("calories", calories);
        fill("protein", protein);
        fill("carbs", carbs);
        fill("fat", fat);
        clickAndLeavePage(By.className("btn-add"));
        return new FoodsPage(driver);
    }

    public String successMessage() {
        return visible(By.className("success")).getText();
    }
}
