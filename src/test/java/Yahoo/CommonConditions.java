package Yahoo;

import Pages.LoginPage;
import driver.DriverFactoryProvider;
import driver.DriverFactory;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.*;
import util.TestListeners;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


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
        String browser = System.getProperty("browser", suiteBrowser);

        LOG.info("Initializing browser: {}", browser);
        LOG.info("Test environment: {}", System.getProperty("env", "dev"));

        DriverFactory factory = DriverFactoryProvider.getFactory(browser);

        LOG.info("Using driver factory: {}",
                factory.getClass().getSimpleName());

        driver = factory.createDriver();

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
