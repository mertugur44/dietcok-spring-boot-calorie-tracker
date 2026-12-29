package com.calorie.tracker.e2e.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.Select;

/** The meal, food and gram fields shared by the add and edit pages. */
class ConsumptionForm {

    private final BasePage page;

    ConsumptionForm(BasePage page) {
        this.page = page;
    }

    void chooseMeal(String mealLabel) {
        new Select(page.visible(By.name("mealType"))).selectByContainsVisibleText(mealLabel);
    }

    /** Uses the searchable Select2 list the way a user does. */
    void chooseFood(String foodName) {
        page.clickable(By.className("select2-selection")).click();
        page.visible(By.className("select2-search__field")).sendKeys(foodName);
        page.clickable(By.xpath(
                "//li[contains(@class, 'select2-results__option')][starts-with(., '" + foodName + "')]")).click();
    }

    void enterGrams(String grams) {
        page.fill("grams", grams);
    }

    void submit() {
        page.clickAndLeavePage(By.className("btn-add"));
    }
}
