package Yahoo;

import Model.EmailMessage;
import Model.User;
import Pages.DraftPage;
import Pages.InboxPage;
import org.testng.annotations.Test;
import service.EmailMessageCreator;

import static org.testng.Assert.assertTrue;

public class YahooMailTest extends YahooLoginSupportTest {

    @Test(dataProvider = "validUsers")
    public void testYahooLogin(User user) {
        InboxPage inboxPage = loginToInbox(user);
        assertTrue(inboxPage.newMessageButtonDisplayed(), "Inbox did not open after login");
    }

    @Test(dataProvider = "validUsers")
    public void createNewEmailDraft(User user) {
        EmailMessage message = EmailMessageCreator.createEmailMessage();
        DraftPage drafts = saveDraftAndOpenFolder(user, message);
        assertTrue(drafts.isDraftPresent(message.subject()), "Saved draft is missing from the drafts folder");
    }

    @Test(dataProvider = "validUsers")
    public void sendEmailDraft(User user) {
        EmailMessage message = EmailMessageCreator.createEmailMessage();
        DraftPage drafts = saveDraftAndOpenFolder(user, message);
        drafts.clickOpenDraft(message.subject());

        assertTrue(drafts.draftTitleMatch(message.subject()), "Draft title does not match");
        assertTrue(drafts.recipientEmailMatch(message.recipient()), "Recipient does not match");
        assertTrue(drafts.emailContentMatch(message.body()), "Draft body does not match");

        drafts.clickSendButton();
        assertTrue(drafts.isSendConfirmationDisplayed(), "Send confirmation is not displayed");
    }

    private DraftPage saveDraftAndOpenFolder(User user, EmailMessage message) {
        InboxPage inboxPage = loginToInbox(user);
        assertTrue(inboxPage.newMessageButtonDisplayed(), "Inbox did not open after login");
        inboxPage.clickNewMessageButton();
        assertTrue(inboxPage.composeWindowDisplayed(), "Compose window did not open");

        inboxPage.fillMessage(message);
        inboxPage.clickCloseAndSaveButton();
        assertTrue(inboxPage.draftEditorClosed(), "Draft editor did not close after saving");

        DraftPage drafts = new DraftPage(driver);
        drafts.clickDraftButton();
        return drafts;
    }
}
