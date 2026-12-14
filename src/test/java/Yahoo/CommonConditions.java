package Yahoo;

import Pages.LoginPage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.testng.annotations.*;
import util.TestListeners;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Locale;
import java.util.Map;

@Listeners(TestListeners.class)
public abstract class CommonConditions {

    protected WebDriver driver;
    private static final Logger LOG = LogManager.getLogger(CommonConditions.class);

    public WebDriver getDriver() {
        return driver;
    }

    @BeforeMethod
    @Parameters("browser")
    public void setUp(@Optional("firefox") String suiteBrowser) {
        String browser = System.getProperty("browser", suiteBrowser)
                .trim()
                .toLowerCase(Locale.ROOT);

        LOG.info("Initializing browser: {}", browser);
        LOG.info("Test environment: {}", System.getProperty("env", "dev"));

        switch (browser) {
            case "firefox" -> {
                FirefoxOptions options = new FirefoxOptions();
                options.addPreference("browser.privatebrowsing.autostart", true);
                if (Boolean.getBoolean("headless")) {
                    options.addArguments("-headless", "-width", "1600", "-height", "1000");
                    options.addPreference("intl.accept_languages", "es-MX,es,en");
                }
                driver = new FirefoxDriver(options);
            }
            case "chrome" -> {
                ChromeOptions options = new ChromeOptions();
                options.addArguments("--incognito", "--force-renderer-accessibility");
                if (Boolean.getBoolean("headless")) {
                    options.addArguments("--headless", "--window-size=1600,1000", "--lang=es-MX");
                    options.setExperimentalOption("prefs", Map.of("intl.accept_languages", "es-MX,es,en"));
                }
                driver = new ChromeDriver(options);
            }
            default -> throw new IllegalArgumentException(
                    "Navegador desconocido. Usa chrome o firefox."
            );
        }
        LOG.info("Browser initialized successfully");
        LOG.info("Navigating to: {}", LoginPage.LOGIN_URL);

        driver.get(LoginPage.LOGIN_URL);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            try {
                LOG.info("Closing browser");
                driver.quit();
                LOG.info("Browser closed successfully");
            } finally {
                driver = null;
            }
        }
    }
}
