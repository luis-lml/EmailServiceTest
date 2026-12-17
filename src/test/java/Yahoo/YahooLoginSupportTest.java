package Yahoo;

import Model.User;
import Pages.InboxPage;
import Pages.LoginPage;
import org.testng.annotations.DataProvider;
import service.UserCreator;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.testng.Assert.assertTrue;

public class YahooLoginSupportTest extends CommonConditions {

    protected record UserCredentials(String username, String password) {
        @Override
        public String toString() {
            return "valid-user";
        }
    }


    @DataProvider(name = "validUsers")
    public Object[][] validUsers() throws IOException {
        return new Object[][] {{ UserCreator.createValidUser() }};
    }

    protected InboxPage loginToInbox(User user) {
        LoginPage loginPage = new LoginPage(getDriver());
        assertTrue(loginPage.LoginHeaderDisplayed(), "Yahoo login header is not displayed");
        assertTrue(loginPage.isUsernameInputDisplayed(), "Username input field is not present");

        loginPage.signIn(user);
        return loginPage.openInbox();
    }

}
