package driver;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.util.Map;

public class ChromeDriverFactory extends DriverFactory {
    @Override
    public WebDriver createDriver() {
        ChromeOptions options = new ChromeOptions();

        options.addArguments(
                "--incognito",
                "--force-renderer-accessibility");
        if (isHeadless()) {
            options.addArguments(
                    "--headless",
                    "--window-size=1600,1000",
                    "--lang=es-MX");
            options.setExperimentalOption(
                    "prefs",
                    Map.of("intl.accept_languages", "es-MX,es,en"));
        }
        return new ChromeDriver(options);
    }
}
