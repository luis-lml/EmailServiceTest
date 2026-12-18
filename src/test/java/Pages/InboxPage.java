package Pages;

import Model.EmailMessage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class InboxPage extends BasePage {

    private static final Logger LOG = LogManager.getLogger(InboxPage.class);

    //Locators
    private static final By NEW_MESSAGE_BUTTON = By.cssSelector(
            "[data-test-id='left-rail-Compose'], " +
            "[data-test-id='left-rail-Compose-icon'], " +
            "[data-test-id='compose-button'], " +
            "button[aria-label='New message'], " +
            "button[aria-label='Compose'], " +
            "button[aria-label='Redactar'], " +
            "button[title='Compose'], " +
            "button[title='Redactar']");
    private static final By TO_INPUT = By.cssSelector("#message-to-field");
    private static final By SUBJECT_INPUT = By.cssSelector("#compose-subject-input");
    private static final By BODY_INPUT = By.cssSelector("div[data-test-id='rte'][contenteditable='true']");
    private static final By CLOSE_AND_SAVE_BUTTON = By.cssSelector("button:has(svg > path[d^='m13.485 12 6.57'])");


    public InboxPage(WebDriver driver) {
        super(driver);
    }

    //Actions & verifications
    boolean isInboxVisible() {
        return driver.findElements(NEW_MESSAGE_BUTTON).stream()
                .anyMatch(WebElement::isDisplayed);
    }

    public boolean newMessageButtonDisplayed() {
        LOG.debug("Checking compose button");
        return wait.until(browser -> isInboxVisible());
    }

    public void clickNewMessageButton() {
        LOG.info("Opening message editor");
        WebElement button = waitForInteractableElement(
                NEW_MESSAGE_BUTTON,
                "New message button was not visible or enabled"
        );
        button.click();
    }

    public boolean composeWindowDisplayed() {
        LOG.debug("Checking message editor");
        return wait.until(browser -> browser.findElements(TO_INPUT).stream()
                .anyMatch(WebElement::isDisplayed));
    }

    public void enterRecipientEmail(String recipientEmail) {
        LOG.debug("Entering recipient");
        waitForInteractableElement(
                TO_INPUT,
                "Recipient input field was not visible or enabled"
        ).sendKeys(recipientEmail);
    }

    public void enterSubject(String subject) {
        LOG.debug("Entering subject");
        waitForInteractableElement(
                SUBJECT_INPUT,
                "Subject input field was not visible or enabled"
        ).sendKeys(subject);
    }

    public void enterBody(String body) {
        LOG.debug("Entering message body");
        waitForInteractableElement(
                BODY_INPUT,
                "Message body editor was not visible or enabled"
        ).sendKeys(body);
    }

    public void fillMessage(EmailMessage message) {
        LOG.info("Filling email message");

        enterRecipientEmail(message.recipient());
        enterSubject(message.subject());
        enterBody(message.body());
    }
    public void clickCloseAndSaveButton() {
        LOG.info("Closing editor to save draft");
        waitForInteractableElement(
                CLOSE_AND_SAVE_BUTTON,
                "Close and save button was not visible or enabled"
        ).click();
    }

    public boolean draftEditorClosed() {
        LOG.debug("Checking that draft editor closed");
        return wait
                .withMessage("Draft editor remained visible after closing")
                .until(ExpectedConditions.and(
                        ExpectedConditions.invisibilityOfElementLocated(
                                SUBJECT_INPUT),
                        ExpectedConditions.invisibilityOfElementLocated(
                                BODY_INPUT)));
    }

    private WebElement waitForInteractableElement(
            By locator, String errorMessage) {
        return wait
                .withMessage(errorMessage)
                .until(ExpectedConditions.refreshed(
                        browser -> browser.findElements(locator).stream()
                                .filter(WebElement::isDisplayed)
                                .filter(WebElement::isEnabled)
                                .findFirst()
                                .orElse(null)));
    }

}
