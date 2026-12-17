package util;

import service.ScreenShotService;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import driver.DriverProvider;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


public final class TestListeners implements ITestListener {

    private static final Logger LOG = LogManager.getLogger(TestListeners.class);
    private final ScreenShotService screenShotService = new ScreenShotService();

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

        if (result.getInstance() instanceof DriverProvider provider) {
            try {
                screenShotService.captureFailure(
                        provider.getDriver(),
                        testName);
            } catch (IllegalStateException exception) {
                LOG.warn("WebDriver unavailable for screenshot: {}",
                        testName, exception);
            }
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
}
