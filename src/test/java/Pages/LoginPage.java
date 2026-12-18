package Pages;

import Model.User;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.WebElement;

import java.util.HashSet;
import java.util.Set;

public class LoginPage extends BasePage {

    private static final Logger LOG = LogManager.getLogger(LoginPage.class);

    public static final String LOGIN_URL = "https://login.yahoo.com/";
    //Locators
    //username input field, next button, login header
    private static final By loginHeader = By.cssSelector("h1.font-title3");
    private static final By USERNAME_INPUT = By.cssSelector("#username");
    private static final By USERNAME_NEXT_BUTTON = By.cssSelector("button[name='signin'][type='submit']");
    //password input field, next button, password header
    private static final By passwordHeader = By.cssSelector("h1.font-title3");
    private static final By PASSWORD_INPUT = By.cssSelector("input#login-passwd, input#login-password");
    private static final By PASSWORD_NEXT_BUTTON = By.cssSelector("button[name='validate'][type='submit']");
    private static final By SKIP_BUTTON =
            By.cssSelector("a[role='button'][data-ylk$='slk:later']");

    private static final By MAIL_LINK = By.cssSelector(
            "a[aria-label='Revisar el correo'], a[aria-label='Check your mail'], " +
            "a[href^='https://mail.yahoo.com/']");

    private String urlBeforeMailClick;
    private Set<String> handlesBeforeMailClick;

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    //Actions & verifications
    //username input field, next button, login header
    public boolean LoginHeaderDisplayed() {
        LOG.debug("Checking login header");
        return wait.until(ExpectedConditions.or(
                ExpectedConditions.textToBe(loginHeader, "Iniciar sesión en Yahoo"),
                ExpectedConditions.textToBe(loginHeader, "Sign in to Yahoo")));
    }
    public void enterUsername(String username) {
        LOG.info("Entering username");
        wait.until(ExpectedConditions.visibilityOfElementLocated(USERNAME_INPUT)).sendKeys(username);
    }
    public boolean isUsernameInputDisplayed() {
        LOG.debug("Checking username field");
        return wait.until(ExpectedConditions.visibilityOfElementLocated(USERNAME_INPUT)).isDisplayed();
    }
    public void clickNextButton() {
        LOG.info("Submitting username");
        wait.until(ExpectedConditions.elementToBeClickable(USERNAME_NEXT_BUTTON)).click();
    }

    //Password input field, login button
    public void passwordHeaderDisplayed() {
        LOG.debug("Checking password prompt");
        wait.until(ExpectedConditions.textToBe(passwordHeader, "Introduce tu contraseña"));
    }
    public boolean passwordValue(String expectedPassword) {
        LOG.debug("Checking password field value");
        String actualPassword = wait
                .until(ExpectedConditions.visibilityOfElementLocated(PASSWORD_INPUT))
                .getDomProperty("value");
        return expectedPassword.equals(actualPassword);
    }
    public void enterPassword(String password) {
        LOG.info("Entering password");
        wait.until(ExpectedConditions.visibilityOfElementLocated(PASSWORD_INPUT)).sendKeys(password);
    }
    public void clickPasswordNextButton() {
        LOG.info("Submitting password");
        wait.until(ExpectedConditions.elementToBeClickable(PASSWORD_NEXT_BUTTON)).click();
    }
    //Login with biometric authentication or code window, skip button.
    public boolean skipButtonDisplayed() {
        LOG.debug("Checking skip button");
        return wait.until(ExpectedConditions.visibilityOfElementLocated(SKIP_BUTTON)).isDisplayed();
    }
    public void clickSkipButton() {
        LOG.info("Skipping optional sign-in prompt");
        wait.until(ExpectedConditions.elementToBeClickable(SKIP_BUTTON)).click();
    }
    public boolean mailLinkDisplayed() {
        LOG.debug("Checking mail link");
        return wait.until(ExpectedConditions.visibilityOfElementLocated(MAIL_LINK)).isDisplayed();
    }
    public void clickMailLink() {
        LOG.info("Opening mail link");
        urlBeforeMailClick = driver.getCurrentUrl();
        handlesBeforeMailClick = new HashSet<>(driver.getWindowHandles());

        wait.until(browser -> browser.findElements(MAIL_LINK).stream()
                .filter(WebElement::isDisplayed)
                .filter(WebElement::isEnabled)
                .findFirst().orElse(null)).click();
    }
    public void switchToNewWindowIfOpened() {
        LOG.debug("Waiting for mail navigation");
        wait.until(browser -> {
            for (String handle : browser.getWindowHandles()) {
                if (!handlesBeforeMailClick.contains(handle)) {
                    browser.switchTo().window(handle);
                    return true;
                }
            }
            return !urlBeforeMailClick.equals(browser.getCurrentUrl());
        });
    }

    public void signIn(User user) {
        LOG.info("Starting Yahoo auth");

        enterUsername(user.username());
        clickNextButton();
        enterPassword(user.password());
        clickPasswordNextButton();

        LOG.info("Credentials submitted");
    }

    private boolean isVisible(By locator) {
        return driver.findElements(locator).stream()
                .anyMatch(WebElement::isDisplayed);
    }

    public InboxPage openInbox() {
        LOG.info("Opening inbox");
        InboxPage inbox = new InboxPage(driver);
        wait.until(browser ->
                inbox.isInboxVisible() || isVisible(MAIL_LINK) || isVisible(SKIP_BUTTON));
        if (!inbox.isInboxVisible() && !isVisible(MAIL_LINK)) {
            clickSkipButton();
            LOG.debug("Waiting for inbox or mail link after skip");
            wait.until(browser -> inbox.isInboxVisible() || isVisible(MAIL_LINK));
        }
        if (!inbox.isInboxVisible()) {
            clickMailLink();
            switchToNewWindowIfOpened();
        }
        return inbox;
    }

}
