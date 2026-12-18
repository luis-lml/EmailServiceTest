package driver;

import decorator.LoggingWebDriverDecorator;
import org.openqa.selenium.WebDriver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class DriverManager {

    private static final Logger LOG =
            LogManager.getLogger(DriverManager.class.getName());

    private static final DriverManager INSTANCE = new DriverManager();

    private final ThreadLocal<WebDriver> driver = new ThreadLocal<>();

    private DriverManager() {
    }

    public static DriverManager getInstance() {
        return INSTANCE;
    }

    public void initializeDriver(String browser) {
        if (driver.get() != null) {
            throw new IllegalStateException(
                    "WebDriver is already initialized for this thread."
            );
        }
        DriverFactory factory = DriverFactoryProvider.getFactory(browser);

        LOG.info("Using driver factory: {}",
                factory.getClass().getSimpleName());

        WebDriver originalDriver = factory.createDriver();
        try {
            LoggingWebDriverDecorator decorator =
                    new LoggingWebDriverDecorator();
            WebDriver decoratedDriver = decorator.decorate(originalDriver);
            driver.set(decoratedDriver);

        } catch (RuntimeException exception) {
            try {
                originalDriver.quit();
            } catch (RuntimeException cleanupError) {
                exception.addSuppressed(cleanupError);
            }
            throw exception;
        }
        LOG.info("WebDriver decorated successfully");
        LOG.info("Browser initialized successfully");
    }

    public WebDriver getDriver() {
        WebDriver webDriver = driver.get();
        if (webDriver == null) {
            throw new IllegalStateException("WebDriver is not initialized for this thread.");
        }
        return webDriver;
    }

    public void quitDriver(){
        WebDriver webDriver = driver.get();
        try {
            if (webDriver != null) {
                LOG.info("Quitting driver for thread: {}", Thread.currentThread().getName());
                webDriver.quit();
                LOG.info("Driver quitted successfully");
            }
        } finally { driver.remove();
        }
    }

}
