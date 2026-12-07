# EmailServiceTest

Yahoo Mail automation tests using Java, Selenium WebDriver, and TestNG.

## Requirements

- JDK 17 (the project compiles with `maven.compiler.source` and `target` set to 17).
- Maven.
- Firefox or Chrome. Selenium Manager locates or downloads the driver when needed.
- A Yahoo test account.

## Test credentials

The `DataProvider` loads credentials from `src/test/resources/testdata/valid-user.csv`.
Use `valid-user.example.csv` as a template and create the local file in this format:

```text
username: "your-test-account@example.com"
password: "your-test-account-password"
```

Do not commit real credentials to the repository or include them in test reports.

## How `testng.xml` works

The `EmailServiceTestSuite` suite runs tests in parallel, with up to three tests at a time.
The `browser` parameter selects Firefox by default. Each `<test>` block selects a method
from `Yahoo.YahooMailTest`:

- `testYahooLogin`: signs in and verifies that the inbox opens.
- `createNewEmailDraft`: creates and verifies a draft.
- `sendEmailDraft`: opens and sends the existing draft with the subject `Test Subject`.

The XML browser setting is passed to `@BeforeMethod`; the Maven property `-Dbrowser=chrome`
selects Chrome instead.

## Running the tests

Run these commands from the project root:

```bash
# Run the full suite defined in testng.xml
mvn test

# Run each test individually (Firefox)
mvn -Dtest=YahooMailTest#testYahooLogin test
mvn -Dtest=YahooMailTest#createNewEmailDraft test
mvn -Dtest=YahooMailTest#sendEmailDraft test

# Example: run one test with Chrome
mvn -Dbrowser=chrome -Dtest=YahooMailTest#testYahooLogin test
```

`sendEmailDraft` requires the test draft to already exist in the account. Run
`createNewEmailDraft` before `sendEmailDraft` to avoid failures. Maven test results are written
to `target/surefire-reports/`.

## Important notes

The `sendEmailDraft` test depends on the draft already existing. Run `createNewEmailDraft`
before `sendEmailDraft` to avoid test failures.

Currently, the test fails in browsers configured to use English. A file still needs to be
created so the test can recognize the browser language and run correctly.
