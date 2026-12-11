package com.tenforce.assessment.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class WelcomePage extends BasePage {
    public WelcomePage(WebDriver driver) {
        super(driver);
    }

    public void openIncidentReports() {
        By incidentReports = By.xpath("//a[@data-ft-type='shortcut' "
                + "and contains(@data-ft-shortcut, 'incident reports') "
                + "and not(contains(@data-ft-shortcut, 'assigned')) "
                + "and .//*[@data-ft-component='workspace' "
                + "and normalize-space()='Incident Management - Leuven']]");
        org.openqa.selenium.WebElement shortcut = wait.until(driver -> driver.findElements(incidentReports).stream()
                .filter(org.openqa.selenium.WebElement::isDisplayed)
                .findFirst()
                .orElse(null));
        wait.until(ExpectedConditions.elementToBeClickable(shortcut)).click();
    }
}
