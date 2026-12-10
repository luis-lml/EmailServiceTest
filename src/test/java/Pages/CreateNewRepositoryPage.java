package Pages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.Reporter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class CreateNewRepositoryPage {

    private static final Logger LOG =
            LogManager.getLogger(CreateNewRepositoryPage.class);

    private static final Path SCREENSHOTS = Path.of("target", "screenshots");

    public void captureFailure(WebDriver driver, String testName) {
        if (!(driver instanceof TakesScreenshot browser)) {
            LOG.warn("No browser screenshot available for {}", testName);
            return;
        }
        try {
            LOG.trace("Capturing browser screenshot for {}", testName);
            byte[] image = browser.getScreenshotAs(OutputType.BYTES);

            Files.createDirectories(SCREENSHOTS);
            Path screenshot = Files.createTempFile(SCREENSHOTS, testName + "-", ".png");
            Files.write(screenshot, image);

            LOG.info("Screenshot for {} saved to {}", testName, screenshot);
            Reporter.log("Screenshot: " + screenshot);
        } catch (IOException | RuntimeException error) {
            LOG.error("Unable to save screenshot for " + testName, error);
        }
    }
}