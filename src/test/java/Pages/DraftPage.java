package Pages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

public class DraftPage extends BasePage {

    private static final Logger LOG = LogManager.getLogger(DraftPage.class);

    private static final By DRAFTS_BUTTON = By.cssSelector(
            "[data-test-id='menu-list-item']:has(a[aria-label='Borradores'], a[aria-label='Drafts'])");
    private static final By DRAFT_ROWS = By.cssSelector(
            "div[data-test-id='message-list-item']");
    private static final By TEST_DRAFT_TITLE = By.cssSelector(
            "span[data-test-id='compose-header-subject']");
    private static final By RECIPIENT_LABELS = By.cssSelector(
            "[data-test-id='collapsed-recipient-container'] span[title], " +
                    "[data-test-id='pill-container'] [role='button'][aria-label]");
    private static final By BODY_INPUT = By.cssSelector(
            "div[data-test-id='rte'][contenteditable='true']");
    private static final By SEND_BUTTON = By.ByXPath.xpath("//button[@data-test-id='compose-send-button' and @aria-disabled='false']");
    private static final By SEND_CONFIRMATION =
            By.cssSelector("div:has(> a[data-test-id='navigate-button'])");


    public DraftPage(WebDriver driver) {
        super(driver);
    }


    public void clickDraftButton() {
        LOG.info("Opening drafts folder");
        wait.until(ExpectedConditions.elementToBeClickable(DRAFTS_BUTTON)).click();
    }
    public boolean isDraftPresent(String subject) {
        LOG.debug("Looking for expected draft");
        return wait.withMessage("Draft with subject '" + subject + "' was not found")
                .until(browser -> browser.findElements(DRAFT_ROWS).stream()
                        .filter(WebElement::isDisplayed)
                        .anyMatch(row -> row.getText().contains(subject)));
    }
    public void clickOpenDraft(String subject) {
        LOG.info("Opening expected draft");
        WebElement draft = wait
                .withMessage("Draft with subject '" + subject + "' was not found")
                .until(browser -> browser.findElements(DRAFT_ROWS).stream()
                        .filter(WebElement::isDisplayed)
                        .filter(row -> row.getText().contains(subject))
                        .findFirst()
                        .orElse(null));
        draft.click();
    }

    public boolean draftTitleMatch(String expectedTitle) {
        LOG.debug("Checking draft subject");
        wait.until(ExpectedConditions.textToBe(TEST_DRAFT_TITLE, expectedTitle));
        return true;
    }
    public boolean recipientEmailMatch(String expectedEmail) {
        LOG.debug("Checking draft recipient");

        return wait
                .withMessage("Expected recipient was not found in the draft")
                .until(browser -> browser.findElements(RECIPIENT_LABELS)
                        .stream()
                        .filter(WebElement::isDisplayed)
                        .map(WebElement::getText)
                        .map(String::trim)
                        .anyMatch(expectedEmail::equals));
    }
    public boolean emailContentMatch(String expectedContent) {
        LOG.debug("Checking draft body");
        return wait.until(browser -> browser.findElements(BODY_INPUT).stream()
                .filter(WebElement::isDisplayed)
                .anyMatch(body -> body.getText().contains(expectedContent)));
    }

    public void clickSendButton() {
        LOG.info("Sending draft");
        wait.until(ExpectedConditions.elementToBeClickable(SEND_BUTTON)).click();
    }
    public boolean isSendConfirmationDisplayed() {
        LOG.debug("Checking send confirmation");
        return wait.until(ExpectedConditions.visibilityOfElementLocated(SEND_CONFIRMATION)).isDisplayed();
    }

}
