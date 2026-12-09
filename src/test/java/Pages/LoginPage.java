package Pages;

import Model.User;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.WebElement;

import java.util.HashSet;
import java.util.Set;

public class LoginPage extends BasePage {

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

    private static final By MAIL_LINK = By.cssSelector("a[aria-label='Revisar el correo']");

    private String urlBeforeMailClick;
    private Set<String> handlesBeforeMailClick;

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    //Actions & verifications
    //username input field, next button, login header
    public boolean LoginHeaderDisplayed() {
        return wait.until(ExpectedConditions.textToBe(loginHeader, "Iniciar sesión en Yahoo"));
    }
    public void enterUsername(String username) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(USERNAME_INPUT)).sendKeys(username);
    }
    public boolean isUsernameInputDisplayed() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(USERNAME_INPUT)).isDisplayed();
    }
    public void clickNextButton() {
        wait.until(ExpectedConditions.elementToBeClickable(USERNAME_NEXT_BUTTON)).click();
    }

    //Password input field, login button
    public void passwordHeaderDisplayed() {
        wait.until(ExpectedConditions.textToBe(passwordHeader, "Introduce tu contraseña"));
    }
    public boolean passwordValue(String expectedPassword) {
        String actualPassword = wait
                .until(ExpectedConditions.visibilityOfElementLocated(PASSWORD_INPUT))
                .getDomProperty("value");
        return expectedPassword.equals(actualPassword);
    }
    public void enterPassword(String password) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(PASSWORD_INPUT)).sendKeys(password);
    }
    public void clickPasswordNextButton() {
        wait.until(ExpectedConditions.elementToBeClickable(PASSWORD_NEXT_BUTTON)).click();
    }
    //Login with biometric authentication or code window, skip button.
    public boolean skipButtonDisplayed() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(SKIP_BUTTON)).isDisplayed();
    }
    public void clickSkipButton() {
        wait.until(ExpectedConditions.elementToBeClickable(SKIP_BUTTON)).click();
    }
    public boolean mailLinkDisplayed() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(MAIL_LINK)).isDisplayed();
    }
    public void clickMailLink() {
        urlBeforeMailClick = driver.getCurrentUrl();
        handlesBeforeMailClick = new HashSet<>(driver.getWindowHandles());

        wait.until(ExpectedConditions.elementToBeClickable(MAIL_LINK)).click();
    }
    public void switchToNewWindowIfOpened() {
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
        enterUsername(user.username());
        clickNextButton();
        enterPassword(user.password());
        clickPasswordNextButton();
    }

    private boolean isVisible(By locator) {
        return driver.findElements(locator).stream()
                .anyMatch(WebElement::isDisplayed);
    }

    public InboxPage openInbox() {
        InboxPage inbox = new InboxPage(driver);
        wait.until(browser ->
                inbox.isInboxVisible() || isVisible(MAIL_LINK) || isVisible(SKIP_BUTTON));
        if (!inbox.isInboxVisible() && !isVisible(MAIL_LINK)) {
            clickSkipButton();
            wait.until(browser -> inbox.isInboxVisible() || isVisible(MAIL_LINK));
        }
        if (!inbox.isInboxVisible()) {
            clickMailLink();
            switchToNewWindowIfOpened();
        }
        return inbox;
    }

}
