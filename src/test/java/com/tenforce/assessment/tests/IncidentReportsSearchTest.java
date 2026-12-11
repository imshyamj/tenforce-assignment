package com.tenforce.assessment.tests;

import com.tenforce.assessment.core.BaseTest;
import com.tenforce.assessment.core.TestConfig;
import com.tenforce.assessment.pages.IncidentReportsPage;
import com.tenforce.assessment.pages.LoginPage;
import com.tenforce.assessment.pages.WelcomePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.IOException;
import java.time.Duration;

public class IncidentReportsSearchTest extends BaseTest {
    @Test
    public void filtersIncidentReportsByConfiguredTitle() throws IOException {
        TestConfig config = TestConfig.load();
        LoginPage loginPage = new LoginPage(getDriver());
        loginPage.open(config.applicationUrl());
        loginPage.signIn(config.username(), config.password());

        WelcomePage welcomePage = new WelcomePage(getDriver());
        welcomePage.openIncidentReports();

        IncidentReportsPage reportsPage = new IncidentReportsPage(getDriver());
        String titleFilter = config.incidentTitleFilter();
        reportsPage.enterSearchTerm(titleFilter);
        reportsPage.applyFilter();

        WebElement matchingReport = new WebDriverWait(getDriver(), Duration.ofSeconds(40)).until(
                ExpectedConditions.visibilityOfElementLocated(By.partialLinkText(titleFilter)));
        captureScreenshot("before-assertion");
        Assert.assertTrue(matchingReport.getText().contains(titleFilter),
                "No incident report title containing '" + titleFilter + "' was shown after filtering.");

        reportsPage.clearSearchTerm();
        reportsPage.applyFilter();
        reportsPage.logout();
    }
}
