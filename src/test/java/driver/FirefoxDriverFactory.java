package driver;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

public class FirefoxDriverFactory extends DriverFactory {
    @Override
    public WebDriver createDriver() {
        FirefoxOptions options = new FirefoxOptions();

        options.addPreference(
                "browser.privatebrowsing.autostart", true);
        if (isHeadless()) {
            options.addArguments(
                    "-headless",
                    "-width",
                    "1600",
                    "-height",
                    "1000");
            options.addPreference(
                    "intl.accept_languages",
                    "es-MX,es,en");
        }
        return new FirefoxDriver(options);
    }
}
