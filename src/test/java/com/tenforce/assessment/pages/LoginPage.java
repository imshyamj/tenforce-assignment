package com.tenforce.assessment.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class LoginPage extends BasePage {
    private static final By USERNAME = By.id("userName");
    private static final By PASSWORD = By.id("password");
    private static final By SIGN_IN = By.id("SignIn");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public void open(String applicationUrl) {
        driver.get(applicationUrl);
        wait.until(ExpectedConditions.visibilityOfElementLocated(USERNAME));
    }

    public void signIn(String username, String password) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(USERNAME)).sendKeys(username);
        driver.findElement(PASSWORD).sendKeys(password);
        driver.findElement(SIGN_IN).click();
        wait.until(ExpectedConditions.urlContains("/welcome"));
    }
}
