package Yahoo;

import org.testng.annotations.DataProvider;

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
    private static final Pattern CREDENTIAL_PATTERN =
            Pattern.compile("(username|password)\\s*:\\s*\"(.+)\"");

    @DataProvider(name = "validUsers")
    public Object[][] validUsers() throws IOException {
        return new Object[][] {{ readCredentials() }};
    }
    private UserCredentials readCredentials() throws IOException {
        InputStream file = getClass().getResourceAsStream("/testdata/valid-user.csv");
        if (file == null) {
            throw new FileNotFoundException("No such file valid-user.csv");
        }
        Map<String, String> fields = new HashMap<>();
        try (var reader = new BufferedReader(new InputStreamReader(file, StandardCharsets.UTF_8))) {
            reader.lines()
                    .map(String::strip)
                    .filter(line -> !line.isEmpty())
                    .forEach((line -> addCredential(fields, line)));
        }
        if (fields.size() != 2) {
            throw new IllegalArgumentException("Username and password are required");
        }
        return new UserCredentials(fields.get("username"), fields.get("password"));
    }

    private void addCredential(Map<String, String> fields, String line) {
        Matcher match = CREDENTIAL_PATTERN.matcher(line);
        if (!match.matches()) {
            throw new IllegalArgumentException("Invalid format in valid-user.csv");
        }
        String key = match.group(1);
        if (fields.putIfAbsent(key, match.group(2)) != null) {
            throw new IllegalArgumentException("Duplicate field: " + key);
        }
    }

    InboxPage loginToInbox(UserCredentials user) {
        LoginPage loginPage = new LoginPage(driver);
        assertTrue(loginPage.LoginHeaderDisplayed(), "Yahoo login header is not displayed");
        assertTrue(loginPage.isUsernameInputDisplayed(), "Username input field is not present");

        loginPage.signIn(user.username(), user.password());
        InboxPage inboxPage = loginPage.openInbox();

        assertTrue(inboxPage.newMessageButtonDisplayed(), "Inbox did not open after login");
        return inboxPage;
    }
}
