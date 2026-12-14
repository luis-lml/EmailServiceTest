package util;

import Pages.CreateNewRepositoryPage;
import Yahoo.CommonConditions;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.IOException;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;


public final class TestListeners implements ITestListener {

    private static final Logger LOG = LogManager.getLogger(TestListeners.class);
    private final CreateNewRepositoryPage createNewRepositoryPage = new CreateNewRepositoryPage();

    @Override
    public void onTestStart(ITestResult result) {
        LOG.info("Starting test: {}", result
                .getMethod()
                .getQualifiedName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        long duration = result.getEndMillis() - result.getStartMillis();
        LOG.info("Test {} passed in {} ms", result
                .getMethod()
                .getQualifiedName(), duration);
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String testName = result.getMethod().getQualifiedName();
        LOG.error("Test {} failed", testName, result.getThrowable());
        if (result.getInstance() instanceof CommonConditions commonConditions) {
            createNewRepositoryPage.captureFailure(commonConditions.getDriver(), testName);
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        LOG.warn("Test {} skipped", result
                .getMethod()
                .getQualifiedName(),
                result.getThrowable());

    }

    @Override
    public void onTestFailedButWithinSuccessPercentage(ITestResult result) {
        LOG.warn("Test {} failed but within success percentage", result
                .getMethod()
                .getQualifiedName());
    }

    @Override
    public void onFinish(ITestContext result) {
        LOG.info("Finished test: {}", result
                .getName());
        LOG.info("Passed tests: {}", result
                .getPassedTests()
                .size());
        LOG.info("Failed tests: {}", result
                .getFailedTests()
                .size());
        LOG.info("Skipped tests: {}", result
                .getSkippedTests()
                .size());
    }

    public void saveScreenshot(ITestResult result) {
        File screenCapture = ((TakesScreenshot) result
                .getTestContext()
                .getAttribute("driver"))
                .getScreenshotAs(OutputType.FILE);
        try {
            FileUtils.copyFile(screenCapture, new File(
                    "target/screenshots/"
                            + result.getName() + "_" + getCurrentTimeAsString() + ".png"));
        } catch (IOException e) {
            LOG.error("Failed to copy screenshot: {}", e.getLocalizedMessage());
        }
    }

    private String getCurrentTimeAsString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
        return ZonedDateTime
                .now()
                .format(formatter);
    }

}
