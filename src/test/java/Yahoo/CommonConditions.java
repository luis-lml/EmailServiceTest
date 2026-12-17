package Yahoo;

import Pages.LoginPage;
import driver.DriverManager;
import driver.DriverProvider;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.*;
import util.TestListeners;


@Listeners(TestListeners.class)
public abstract class CommonConditions implements DriverProvider {

    private final DriverManager driverManager = DriverManager.getInstance();
    private static final Logger LOG = LogManager.getLogger(CommonConditions.class);

    @Override
    public WebDriver getDriver() {
        return driverManager.getDriver();
    }

    @BeforeMethod
    @Parameters("browser")
    public void setUp(@Optional("firefox") String suiteBrowser) {

        String browser = System.getProperty("browser", suiteBrowser);

        LOG.info("Initializing browser: {}", browser);
        LOG.info("Test environment: {}", System.getProperty("env", "dev"));

        driverManager.initializeDriver(browser);

        LOG.info("Navigating to: {}", LoginPage.LOGIN_URL);

        getDriver().get(LoginPage.LOGIN_URL);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        driverManager.quitDriver();
    }
}
