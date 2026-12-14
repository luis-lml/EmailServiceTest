# EmailServiceTest

End-to-end tests for Yahoo Mail with Java 17, Selenium WebDriver, TestNG and Maven.
Start with **Smoke** to check sign-in without creating or sending a message.

## What each test does

| Test method | Smoke | Regression | Effect on the test mailbox |
| --- | --- | --- | --- |
| `testYahooLogin` | Yes | Yes | Signs in and checks that the compose button is visible. |
| `createNewEmailDraft` | No | Yes | Saves a new draft, verifies it appears in Drafts and leaves it there. |
| `sendEmailDraft` | No | Yes | Creates its own draft, reopens it, checks the subject, recipient and body, sends it and verifies the confirmation. |

Each draft gets a new UUID in its subject. Both draft tests can run alone, in either
order or on a retry. Neither needs a pre-existing draft. A failed run may leave its
own draft in the mailbox.

Regression, the root `testng.xml`, an unfiltered `mvn test` and
the standalone send test all **send a real message** to `test@example.com`. Use a
dedicated test account. A send confirmation does not verify delivery.

## Local setup

Install JDK 17, Maven and Firefox or Chrome. Check `mvn -version` to confirm Maven
uses Java 17. Selenium Manager resolves the browser driver. The first run may need
network access to download it.

Run the following commands from the repository root. Create the file for the
environment you plan to use in `src/test/resources/testdata/`. Both profiles
sign in at the same Yahoo URL. Each uses its own credential keys.

**dev.properties**

```properties
devdata.username=dev-account@example.com
devdata.password=replace-me
```

**qa.properties**

```properties
qadata.username=qa-account@example.com
qadata.password=replace-me
```

Use UTF-8 and replace the placeholders. Git ignores both files. Keep credentials
out of source control and command-line arguments. For an external file, set
`YAHOO_TEST_DATA_FILE` to its absolute path. It takes precedence over the local
classpath file and must contain the keys for the selected environment.

## Run tests

| Setting | Values | Default |
| --- | --- | --- |
| `-Dbrowser` | `firefox`, `chrome` | `firefox` |
| `-Denv` | `dev`, `qa` | `dev` |
| `-Dheadless` | `true`, `false` | `false` locally, `true` on Jenkins |

```bash
# Compile without opening a browser
mvn clean test-compile

# Smoke on Firefox with DEV
mvn clean test -Dbrowser=firefox -Denv=dev \
  -Dsurefire.suiteXmlFiles=src/test/resources/suites/smoketest.xml

# Login only on Chrome with QA
mvn test -Dbrowser=chrome -Denv=qa -Dheadless=true '-Dtest=YahooMailTest#testYahooLogin'

# Create and verify one draft without sending
mvn test '-Dtest=YahooMailTest#createNewEmailDraft'
```

The following commands **send mail**. Each can run independently.

```bash
# Create, verify and send a fresh draft
mvn test '-Dtest=YahooMailTest#sendEmailDraft'

# Run the three Regression scenarios
mvn clean test -Dbrowser=chrome -Denv=qa \
  -Dsurefire.suiteXmlFiles=src/test/resources/suites/regressiontest.xml
```

The root `testng.xml` is an alternative suite with three parallel test blocks.
Select it explicitly with `-Dsurefire.suiteXmlFiles=testng.xml`. The named Smoke
and Regression suites are in `src/test/resources/suites/`.

## Jenkins

Configure a Pipeline job with **Pipeline script from SCM**, Git, the repository
URL, branch `*/main` and script path `Jenkinsfile`. Configure the Jenkins tools
`JDK17` and `Maven3`. The agent needs Git and the selected browser.

Store the two properties files as Jenkins **Secret file** credentials.

| ENVIRONMENT | Credential ID | File |
| --- | --- | --- |
| `dev` | `yahoo-dev-properties` | `dev.properties` |
| `qa` | `yahoo-qa-properties` | `qa.properties` |

The first run uses Firefox, DEV and Smoke. For later runs, choose **Build with
Parameters** and set `BROWSER`, `ENVIRONMENT` and `SUITE` (`smoke` or `regression`).
The pipeline performs a clean test compilation, binds the selected file to
`YAHOO_TEST_DATA_FILE` for the TestNG stage and runs the suite headlessly. Jenkins
queues concurrent builds of this job. Each build has a 15-minute timeout.

## Results and troubleshooting

| Evidence | Local path | Jenkins |
| --- | --- | --- |
| Test results | `target/surefire-reports/TEST-*.xml` | Build test report and job **Test Result Trend** |
| Failure screenshots | `target/screenshots/*.png` | **Build Artifacts** when Selenium captured a screenshot |
| Execution log | `target/logs/test-results.log` | **Console Output** |

Log4j2 writes to the console and rotates the log file daily. The failure listener
logs the exception and the screenshot path when a browser is available. Restrict
access to reports and screenshots because they may show mailbox data.
`mvn clean` removes previous local evidence under `target/`.

For a missing credential key, check `-Denv` and its matching prefix. For a timeout,
inspect the last logged page action and the screenshot. Headless runs request
Spanish. The login check also accepts English, and the drafts locator recognizes
both `Borradores` and `Drafts`.
