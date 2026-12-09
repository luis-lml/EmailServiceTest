package Yahoo;

import Model.User;
import Pages.DraftPage;
import Pages.InboxPage;
import org.testng.annotations.*;

import static org.testng.Assert.assertTrue;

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

        inboxPage.enterRecipientEmail("test@example.com");
        inboxPage.enterSubject("Test Subject");
        inboxPage.enterBody("This is a test email body.");
        inboxPage.clickCloseAndSaveButton();
        assertTrue(inboxPage.draftEditorClosed(), "Draft editor did not close after saving");

        DraftPage draftPage = new DraftPage(driver);
        draftPage.clickDraftButton();
        assertTrue(draftPage.isDraftPresent("Test Subject"), "Draft email is not present in the drafts folder");
    }

    @Test(dataProvider = "validUsers")
    public void sendEmailDraft(User user) {
        InboxPage inboxPage = loginToInbox(user);
        assertTrue(inboxPage.newMessageButtonDisplayed(), "Inbox did not open after login");

        DraftPage draftPage = new DraftPage(driver);

        draftPage.clickDraftButton();
        draftPage.isDraftPresent("Test Subject");
        draftPage.clickOpenDraft("Test Subject");

        assertTrue(draftPage.draftTitleMatch("Test Subject"), "Draft title does not match");
        assertTrue(draftPage.recipientEmailMatch("test@example.com"), "Recipient email is not displayed");
        assertTrue(draftPage.emailContentMatch("This is a test email body."), "Email content does not match");

        draftPage.clickSendButton();
        assertTrue(draftPage.isSendConfirmationDisplayed(), "Send confirmation is not displayed");
    }
}
