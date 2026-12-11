package com.tenforce.assessment.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Objects;

/** Shared browser and explicit-wait access for Page Object classes. */
public abstract class BasePage {
    private static final By USER_MENU_BUTTON = By.xpath("//button[@id='showUserMenuButton']");
    private static final By LOGOUT_LINK = By.xpath("//a[@data-ft-usermenu='logout']");

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = Objects.requireNonNull(driver, "driver");
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
    }

    public void logout() {
        wait.until(ExpectedConditions.elementToBeClickable(USER_MENU_BUTTON)).click();
        wait.until(ExpectedConditions.elementToBeClickable(LOGOUT_LINK)).click();
    }
}
