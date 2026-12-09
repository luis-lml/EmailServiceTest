package Yahoo;

import Pages.LoginPage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

import java.util.Locale;

public abstract class CommonConditions {

    protected WebDriver driver;

    @BeforeMethod
    @Parameters("browser")
    public void setUp(@Optional("firefox") String suiteBrowser) {
        String browser = System.getProperty("browser", suiteBrowser)
                .trim()
                .toLowerCase(Locale.ROOT);

        switch (browser) {
            case "firefox" -> {
                FirefoxOptions options = new FirefoxOptions();
                options.addPreference("browser.privatebrowsing.autostart", true);
                driver = new FirefoxDriver(options);
            }
            case "chrome" -> {
                ChromeOptions options = new ChromeOptions();
                options.addArguments("--incognito", "--force-renderer-accessibility");
                driver = new ChromeDriver(options);
            }
            default -> throw new IllegalArgumentException(
                    "Navegador desconocido. Usa chrome o firefox."
            );
        }
        driver.get(LoginPage.LOGIN_URL);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }
}
