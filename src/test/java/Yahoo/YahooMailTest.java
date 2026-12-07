package Yahoo;

import com.beust.jcommander.Parameter;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.testng.annotations.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.testng.Assert.assertTrue;

public class YahooMailTest  {
    private WebDriver driver;

    @BeforeMethod
    @Parameter(names = "browser")
    public void setUp(@Optional("firefox") String suiteBrowser) {
        String browser = System.getProperty("browser", suiteBrowser)
                .trim()
                .toLowerCase(Locale.ROOT);

        switch (browser) {
            case "firefox" -> {
                FirefoxOptions options = new FirefoxOptions();
                options.addPreference("browser.privatebrowsing.autostart", true);
                driver = new FirefoxDriver(options);
            }
            case "chrome" -> {
                ChromeOptions options = new ChromeOptions();
                options.addArguments("--incognito", "--force-renderer-accessibility");
                driver = new ChromeDriver(options);
            }
            default -> throw new IllegalArgumentException(
                    "Navegador desconocido. Usa chrome o firefox."
            );
        }
        driver.get(LoginPage.LOGIN_URL);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    private record UserCredentials(String username, String password) {
        @Override
        public String toString() {
            return "valid-user";
        }
    }

    @DataProvider(name = "validUsers")
    public Object[][] validUsers() throws IOException {
        return new Object[][] {{ readCredentials() }};
    }
    private UserCredentials readCredentials() throws IOException {
        InputStream file = getClass().getResourceAsStream("/testdata/valid-user.csv");
        if (file == null) {
            throw new FileNotFoundException("No se encontró valid-user.csv");
        }
        Pattern format = Pattern.compile("(username|password)\\s*:\\s*\"(.+)\"");
        Map<String, String> fields = new HashMap<>();

        try (var reader = new BufferedReader(new InputStreamReader(file, StandardCharsets.UTF_8))) {
            reader.lines().filter(line -> !line.isBlank())
                    .forEach(line -> {
                Matcher match = format.matcher(line.strip());
                if (!match.matches()) {
                    throw new IllegalArgumentException("Formato inválido en valid-user.csv");
                }
                if (fields.putIfAbsent(match.group(1), match.group(2)) != null) {
                    throw new IllegalArgumentException("Campo duplicado: " + match.group(1));
                }
            });
        }
        if (fields.size() != 2) {
            throw new IllegalArgumentException("Se requieren username y password");
        }
        return new UserCredentials(fields.get("username"), fields.get("password"));
    }

    private InboxPage loginToInbox(UserCredentials user) {
        LoginPage loginPage = new LoginPage(driver);

        assertTrue(loginPage.LoginHeaderDisplayed(), "Yahoo login header is not displayed");
        assertTrue(loginPage.isUsernameInputDisplayed(), "Username input field is not present");

        loginPage.enterUsername(user.username());
        loginPage.clickNextButton();

        loginPage.passwordHeaderDisplayed();
        loginPage.enterPassword(user.password());
        loginPage.clickPasswordNextButton();

        loginPage.skipButtonDisplayed();
        loginPage.clickSkipButton();

        loginPage.mailLinkDisplayed();
        loginPage.clickMailLink();
        loginPage.switchToNewWindowIfOpened();

        InboxPage inboxPage = new InboxPage(driver);
        assertTrue(inboxPage.newMessageButtonDisplayed(), "Inbox did not open after login");

        return inboxPage;
    }

    @Test(dataProvider = "validUsers")
    public void testYahooLogin(UserCredentials user) {
        loginToInbox(user);
    }

    @Test(dataProvider = "validUsers")
    public void createNewEmailDraft(UserCredentials user) {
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
    public void sendEmailDraft(UserCredentials user) {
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
