package com.calorie.tracker.e2e.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class EditConsumptionPage extends AuthenticatedPage {

    EditConsumptionPage(WebDriver driver) {
        super(driver, By.cssSelector("form[action$='/edit']"));
    }

    public DailyViewPage save(String mealLabel, String grams) {
        ConsumptionForm form = new ConsumptionForm(this);
        form.chooseMeal(mealLabel);
        form.enterGrams(grams);
        form.submit();
        return new DailyViewPage(driver);
    }
}
