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
        LOG.info("Starting test: {}", result.getMethod().getQualifiedName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String testName = result.getMethod().getQualifiedName();
        if (result.getInstance() instanceof CommonConditions commonConditions) {
            createNewRepositoryPage.captureFailure(commonConditions.getDriver(), testName);
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
    }

    @Override
    public void onTestFailedButWithinSuccessPercentage(ITestResult result) {
    }

    @Override
    public void onFinish(ITestContext result) {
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
        return ZonedDateTime.now().format(formatter);
    }

}
