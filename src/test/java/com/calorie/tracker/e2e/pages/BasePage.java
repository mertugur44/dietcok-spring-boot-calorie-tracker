package com.calorie.tracker.e2e.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/** Waits for the page's marker element on creation, so tests never act on a page that is still loading. */
abstract class BasePage {

    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    protected final WebDriver driver;
    private final WebDriverWait wait;

    protected BasePage(WebDriver driver, By marker) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, TIMEOUT);
        visible(marker);
    }

    protected WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement clickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected void fill(String fieldName, String value) {
        WebElement field = visible(By.name(fieldName));
        field.clear();
        field.sendKeys(value);
    }

    /** Clicks and waits until the current document is replaced, even when the URL stays the same. */
    protected void clickAndLeavePage(By locator) {
        WebElement currentDocument = driver.findElement(By.tagName("html"));
        clickable(locator).click();
        wait.until(ExpectedConditions.stalenessOf(currentDocument));
    }
}
