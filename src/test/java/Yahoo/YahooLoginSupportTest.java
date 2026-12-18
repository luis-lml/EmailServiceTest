package Yahoo;

import Model.User;
import Pages.InboxPage;
import Pages.LoginPage;

import java.io.*;
import static org.testng.Assert.assertTrue;

public class YahooLoginSupportTest extends CommonConditions {

    protected InboxPage loginToInbox(User user) {
        LoginPage loginPage = new LoginPage(getDriver());
        assertTrue(loginPage.LoginHeaderDisplayed(), "Yahoo login header is not displayed");
        assertTrue(loginPage.isUsernameInputDisplayed(), "Username input field is not present");

        loginPage.signIn(user);
        return loginPage.openInbox();
    }

}
