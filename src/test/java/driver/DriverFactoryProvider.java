package driver;

import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;

public final class DriverFactoryProvider {

        private static final Map<String, Supplier<DriverFactory>> DRIVER_FACTORIES = Map.of(
                "chrome", ChromeDriverFactory::new,
                "firefox", FirefoxDriverFactory::new
        );
    private DriverFactoryProvider() {
    }

    public static DriverFactory getFactory(String browser) {

        if (browser == null || browser.isBlank()) {
            throw new IllegalArgumentException("Browser name cannot be null or blank.");
        }
        String browserName = browser.trim().toLowerCase(Locale.ROOT);
        Supplier<DriverFactory> factory = DRIVER_FACTORIES.get(browserName);
        if (factory == null) {
            throw new IllegalArgumentException(
                    "Unknown browser: " + browser
                            + ". Use 'chrome' or 'firefox'.");
        }
        return factory.get();
    }
}
