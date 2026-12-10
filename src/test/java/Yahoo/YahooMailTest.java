package Yahoo;

import Model.User;
import Pages.DraftPage;
import Pages.InboxPage;
import org.testng.annotations.*;

import static org.testng.Assert.assertTrue;
import Model.EmailMessage;
import service.EmailMessageCreator;

public class YahooMailTest extends YahooLoginSupportTest {


    @Test(dataProvider = "validUsers")
    public void testYahooLogin(User user) {
        InboxPage inboxPage = loginToInbox(user);
        assertTrue(inboxPage.newMessageButtonDisplayed(), "Inbox did not open after login");
    }

    @Test(dataProvider = "validUsers")
    public void createNewEmailDraft(User user) {
        InboxPage inboxPage = loginToInbox(user);
        inboxPage.clickNewMessageButton();
        assertTrue(inboxPage.composeWindowDisplayed(), "Compose window did not open");

        EmailMessage message = EmailMessageCreator.createEmailMessage();
        inboxPage.fillMessage(message);
        inboxPage.clickCloseAndSaveButton();
        assertTrue(inboxPage.draftEditorClosed(), "Draft editor did not close after saving");

        DraftPage draftPage = new DraftPage(driver);
        draftPage.clickDraftButton();
        assertTrue(draftPage.isDraftPresent(message.subject()),"Draft email is not present in the drafts folder"
        );
    }

    @Test(dataProvider = "validUsers")
    public void sendEmailDraft(User user) {
        InboxPage inboxPage = loginToInbox(user);
        assertTrue(inboxPage.newMessageButtonDisplayed(), "Inbox did not open after login");

        DraftPage draftPage = new DraftPage(driver);
        draftPage.clickDraftButton();
        EmailMessage message = EmailMessageCreator.createEmailMessage();
        draftPage.clickOpenDraft(message.subject());

        assertTrue(draftPage.draftTitleMatch(message.subject()), "Draft title does not match");
        assertTrue(draftPage.recipientEmailMatch(message.recipient()), "Recipient does not match");
        assertTrue(draftPage.emailContentMatch(message.body()), "Draft body does not match");

        draftPage.clickSendButton();
        assertTrue(draftPage.isSendConfirmationDisplayed(), "Send confirmation is not displayed");
    }
}
