package driver;

import org.openqa.selenium.WebDriver;

public abstract class DriverFactory {
    public abstract WebDriver createDriver();

    protected boolean isHeadless() {
        return Boolean.getBoolean("headless");
    }
}
