package com.tenforce.assessment.pages;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class IncidentReportsPage extends BasePage {
    private static final By SEARCH = By.xpath("//td[@data-ft-column-label='Title' and contains(@class,'titlefilter')]//div[@class='filter-container']/input");
    private static final By FILTER = By.xpath("//a[@class='search']");

    public IncidentReportsPage(WebDriver driver) {
        super(driver);
    }

    public void enterSearchTerm(String incidentTitle) {
        var searchField = wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH));
        searchField.clear();
        searchField.sendKeys(incidentTitle);
    }

    public void clearSearchTerm() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH)).clear();
    }

    public void applyFilter() {
        wait.until(ExpectedConditions.elementToBeClickable(FILTER)).click();
    }
}
