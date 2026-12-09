package Yahoo;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class InboxPage extends BasePage {

    //Locators
    private static final By NEW_MESSAGE_BUTTON = By.cssSelector(
            "[data-test-id='left-rail-Compose-icon'], " +
            "button[aria-label='New message'], " +
            "[data-test-id='compose-button']");
    private static final By TO_INPUT = By.cssSelector("#message-to-field");
    private static final By SUBJECT_INPUT = By.cssSelector("#compose-subject-input");
    private static final By BODY_INPUT = By.cssSelector("div[data-test-id='rte'][contenteditable='true']");
    private static final By CLOSE_AND_SAVE_BUTTON = By.cssSelector("button:has(svg > path[d^='m13.485 12 6.57'])");
    private static final By DRAFTS_COUNT = By.cssSelector(
                    "[data-test-id='menu-list-item']:has(a[aria-label='Borradores']) " +
                    "[data-test-id='badge'] > span");

    public InboxPage(WebDriver driver) {
        super(driver);
    }

    //Actions & verifications
    boolean isInboxVisible() {
        return driver.findElements(NEW_MESSAGE_BUTTON).stream()
                .anyMatch(WebElement::isDisplayed);
    }
    public boolean newMessageButtonDisplayed() {
        return wait.until(browser -> isInboxVisible());
    }
    public void clickNewMessageButton() {
        wait.until(browser -> browser.findElements(NEW_MESSAGE_BUTTON).stream()
                .filter(WebElement::isDisplayed)
                .findFirst()
                .orElseThrow(() -> new RuntimeException("New Message button not found"))
        ).click();
    }
    public boolean composeWindowDisplayed() {
        return wait.until(browser -> browser.findElements(TO_INPUT).stream()
                .anyMatch(WebElement::isDisplayed));
    }
    public void enterRecipientEmail(String recipientEmail) {
        wait.until(browser -> browser.findElements(TO_INPUT).stream()
                .filter(WebElement::isDisplayed)
                .findFirst()
                .orElseThrow(() -> new RuntimeException("To input field not found"))
        ).sendKeys(recipientEmail);
    }
    public void enterSubject(String subject) {
        wait.until(browser -> browser.findElements(SUBJECT_INPUT).stream()
                .filter(WebElement::isDisplayed)
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Subject input field not found"))
        ).sendKeys(subject);
    }
    public void enterBody(String body) {
        wait.until(browser -> browser.findElements(BODY_INPUT).stream()
                .filter(WebElement::isDisplayed)
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Body input field not found"))
        ).sendKeys(body);
    }
    public void clickCloseAndSaveButton() {
        wait.until(browser -> browser.findElements(CLOSE_AND_SAVE_BUTTON).stream()
                .filter(WebElement::isDisplayed)
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Close and Save button not found"))
        ).click();
    }
    public boolean draftEditorClosed() {
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(TO_INPUT));
    }

}
