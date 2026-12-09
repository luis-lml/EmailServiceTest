# EmailServiceTest

Yahoo Mail automation tests using Java, Selenium WebDriver, and TestNG.

## Requirements

- JDK 17 (the project compiles with `maven.compiler.source` and `target` set to 17).
- Maven.
- Firefox or Chrome. Selenium Manager locates or downloads the driver when needed.
- A Yahoo test account.

## Test credentials

Select the Yahoo test account with the Maven system property `-Denv`. The default is
`dev`. The supported values are lowercase `dev` and `qa`. Both use the same Yahoo
login URL.

Create the UTF-8 properties file for the environment you want to run. Use the
environment-specific keys below and replace the example values with your test
credentials. Write the values without surrounding quotes because Java properties
preserve those quotes as part of the value.

**`src/test/resources/testdata/dev.properties`**

```properties
devdata.username=dev-account@example.com
devdata.password=example-dev-password
```

**`src/test/resources/testdata/qa.properties`**

```properties
qadata.username=qa-account@example.com
qadata.password=example-qa-password
```

The `validUsers` data provider calls `UserCreator.createValidUser()`.
`UserCreator` asks `TestDataReader` for `username` and `password` and passes
the resulting `Model.User` to the test. The reader adds the selected prefix
(`devdata.` or `qadata.`) when looking up each key.

Keep files containing real credentials out of Git. The current `.gitignore` does
not cover these two properties files.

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
# Run the tests discovered by Maven using the default dev account
mvn test

# Run each test individually (Firefox)
mvn -Dtest=YahooMailTest#testYahooLogin test
mvn -Dtest=YahooMailTest#createNewEmailDraft test
mvn -Dtest=YahooMailTest#sendEmailDraft test

# Run the login test with the dev account in Firefox
mvn -Denv=dev -Dbrowser=firefox '-Dtest=YahooMailTest#testYahooLogin' test

# Run the same test with the QA account in Chrome
mvn -Denv=qa -Dbrowser=chrome '-Dtest=YahooMailTest#testYahooLogin' test
```

`sendEmailDraft` requires the test draft to already exist in the account. Run
`createNewEmailDraft` in the same environment before `sendEmailDraft` to avoid failures. Maven test results are written
to `target/surefire-reports/`.

## Important notes

The `sendEmailDraft` test depends on the draft already existing. Run `createNewEmailDraft`
before `sendEmailDraft` to avoid test failures.

Currently, the test fails in browsers configured to use English. A file still needs to be
created so the test can recognize the browser language and run correctly.
