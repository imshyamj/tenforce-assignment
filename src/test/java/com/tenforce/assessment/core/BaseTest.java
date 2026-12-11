package com.tenforce.assessment.core;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Base lifecycle for UI tests: driver setup, Extent logging, and per-test screenshots. */
public abstract class BaseTest {
    private static final Path REPORT_DIR = Path.of("target", "extent-report");
    private static final Path SCREENSHOT_DIR = Path.of("target", "screenshots");
    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS");
    private static ExtentReports extent;

    private final ThreadLocal<WebDriver> driver = new ThreadLocal<>();
    private final ThreadLocal<ExtentTest> reportTest = new ThreadLocal<>();
    private final ThreadLocal<String> screenshotTestName = new ThreadLocal<>();
    private final ThreadLocal<Boolean> screenshotCaptured = ThreadLocal.withInitial(() -> false);

    @BeforeSuite(alwaysRun = true)
    public void initializeReport() throws IOException {
        Files.createDirectories(REPORT_DIR);
        extent = new ExtentReports();
        extent.attachReporter(new ExtentSparkReporter(REPORT_DIR.resolve("index.html").toString()));
    }

    @BeforeMethod(alwaysRun = true)
    public void startTest(ITestResult result) {
        String browser = System.getProperty("browser", "chrome");
        reportTest.set(extent.createTest(result.getTestClass().getRealClass().getSimpleName()
                + " :: " + result.getMethod().getMethodName()).assignCategory(browser));
        screenshotTestName.set(result.getTestClass().getRealClass().getSimpleName() + "-"
                + result.getMethod().getMethodName());
        screenshotCaptured.set(false);
        driver.set(DriverFactory.create(browser));
    }

    @AfterMethod(alwaysRun = true)
    public void captureAndClose(ITestResult result) throws IOException {
        WebDriver currentDriver = driver.get();
        ExtentTest currentTest = reportTest.get();
        try {
            if (currentDriver != null && !screenshotCaptured.get()) {
                captureScreenshot("after-test");
            }

            if (result.getStatus() == ITestResult.FAILURE) {
                currentTest.fail(result.getThrowable());
            } else if (result.getStatus() == ITestResult.SKIP) {
                currentTest.skip(result.getThrowable());
            } else {
                currentTest.pass("Test passed");
            }
        } finally {
            if (currentDriver != null) {
                currentDriver.quit();
            }
            driver.remove();
            reportTest.remove();
            screenshotTestName.remove();
            screenshotCaptured.remove();
        }
    }

    /** Captures and attaches the first screenshot checkpoint for this test. */
    protected void captureScreenshot(String stage) throws IOException {
        if (screenshotCaptured.get()) {
            return;
        }

        WebDriver currentDriver = getDriver();
        ExtentTest currentTest = reportTest.get();
        Files.createDirectories(SCREENSHOT_DIR);
        String safeStage = stage.replaceAll("[^A-Za-z0-9_-]", "_");
        String safeName = screenshotTestName.get() + "-" + safeStage + "-"
                + TIMESTAMP.format(LocalDateTime.now());
        Path screenshot = SCREENSHOT_DIR.resolve(safeName + ".png");
        byte[] image = ((TakesScreenshot) currentDriver).getScreenshotAs(OutputType.BYTES);
        Files.write(screenshot, image);
        currentTest.info("Screenshot captured at " + stage + ": " + screenshot)
                .info(MediaEntityBuilder.createScreenCaptureFromPath(
                        "../" + SCREENSHOT_DIR.getFileName() + "/" + screenshot.getFileName()).build());
        screenshotCaptured.set(true);
    }

    @AfterSuite(alwaysRun = true)
    public void flushReport() {
        if (extent != null) {
            extent.flush();
        }
    }

    protected WebDriver getDriver() {
        WebDriver current = driver.get();
        if (current == null) {
            throw new IllegalStateException("WebDriver is not initialized for this test.");
        }
        return current;
    }
}
