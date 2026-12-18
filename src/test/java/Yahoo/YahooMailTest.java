package Yahoo;

import provider.UserDataProvider;
import Model.EmailMessage;
import Model.User;
import Pages.DraftPage;
import Pages.InboxPage;
import org.testng.ITestContext;
import org.testng.annotations.Test;
import service.EmailMessageCreator;

import static org.testng.Assert.assertTrue;

public class YahooMailTest extends YahooLoginSupportTest {

    @Test(
            dataProvider = "validUsers",
            dataProviderClass = UserDataProvider.class)
    public void testYahooLogin(User user) {
        InboxPage inboxPage = loginToInbox(user);
        assertTrue(inboxPage.newMessageButtonDisplayed(), "Inbox did not open after login");
    }

    @Test(
            dataProvider = "validUsers",
            dataProviderClass = UserDataProvider.class)
    public void testYahooMailFlow(User user, ITestContext context) {
        String flow = context.getCurrentXmlTest().getParameter("flow");

        InboxPage inboxPage = loginToInbox(user);
        assertTrue(inboxPage.newMessageButtonDisplayed(),
                "Inbox did not open after login"
        );
        if ("smoke".equalsIgnoreCase(flow)) {
            return;
        }
        assertTrue(flow == null || "regression".equalsIgnoreCase(flow),
                "Unknown test flow: " + flow
        );
        EmailMessage message = EmailMessageCreator.createEmailMessage();
        createDraft(inboxPage, message);

        DraftPage draftPage = openDraftsFolder(message);
        verifyDraft(draftPage, message);

        sendDraft(draftPage);
    }


    private void createDraft(InboxPage inboxPage, EmailMessage message) {
        inboxPage.clickNewMessageButton();
        assertTrue(inboxPage.composeWindowDisplayed(),
                "Compose window did not open"
        );
        inboxPage.fillMessage(message);
        inboxPage.clickCloseAndSaveButton();
        assertTrue(inboxPage.draftEditorClosed(),
                "Draft editor did not close after saving"
        );
    }

    private DraftPage openDraftsFolder(EmailMessage message) {
        DraftPage draftPage = new DraftPage(getDriver());
        draftPage.clickDraftButton();
        assertTrue(draftPage.isDraftPresent(message.subject()),
                "Draft email is not present in the drafts folder"
        );
        return draftPage;
    }

    private void verifyDraft(DraftPage draftPage, EmailMessage message) {
        draftPage.clickOpenDraft(message.subject());
        assertTrue(draftPage.draftTitleMatch(message.subject()),
                "Draft title does not match"
        );
        assertTrue(draftPage.recipientEmailMatch(message.recipient()),
                "Recipient does not match"
        );
        assertTrue(draftPage.emailContentMatch(message.body()),
                "Draft body does not match"
        );
    }

    private void sendDraft(DraftPage draftPage) {
        draftPage.clickSendButton();
        assertTrue(draftPage.isSendConfirmationDisplayed(),
                "Send confirmation is not displayed"
        );
    }

}
