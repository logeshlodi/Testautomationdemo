# Learning roadmap

Work through the steps in order. Each one names the file to read and the command to run. All commands run in the `project-selenium-testng-hybrid` folder.

| # | Topic | Read | Try |
|---|---|---|---|
| 1 | Installation | [Execution guide](execution-guide.md) | `java -version`, `./mvnw -v` |
| 2 | Project setup | `pom.xml` (comments explain each dependency) | `./mvnw verify -Pno-browser` |
| 3 | Configuration | `config/Config.java`, `config.properties` | `./mvnw verify -Dbrowser=firefox` |
| 3b | Typed settings and target | `config/Settings.java`, `SettingsTest` | `./mvnw test -Dtest=LoginPageTest -Dbrowser=chorme -Dheadless=yes` and read the one message before any browser starts |
| 4 | Starting a browser | `driver/DriverFactory.java` | `./mvnw test -Dtest=LoginPageTest#loginPageHasTheStoreTitle` |
| 5 | Base test class | `base/TestBase.java` | Break `tearDown` and see browsers pile up, then undo |
| 6 | Locators | `pages/LoginPage.java`, `pages/HomePage.java` (id, css, xpath) | Open `practice-site/admin/login.html` in a browser and inspect the ids |
| 7 | Waits | `pages/BasePage.java` | Raise the 300 ms delay in `login.html` above `explicit.wait.seconds` and watch the timeout |
| 8 | Assertions | `tests/LoginPageTest.java` (AssertJ) | Change an expected text and read the failure |
| 9 | Forms: radio, checkbox, text | `pages/SignupPage.java` | `./mvnw test -Dtest=SignupPageTest` |
| 10 | Test data objects (Builder) | `model/Customer.java` | Add a phone field with a default |
| 10b | Test data factory | `testdata/CustomerFactory.java`, `SignupPageTest` | Run `SignupPageTest` twice with the same `-Ddata.seed=` from the log and compare the names |
| 11 | Soft assertions | `SignupPageTest#anEmptyFormShowsEveryMessage` | Make two checks fail at once |
| 12 | Data-driven testing (Excel) | `testdata/ExcelReader.java`, `dataproviders/LoginDataProviders.java`, `login-data.xlsx` | Add a row to `InvalidLogin` |
| 13 | Page Object Model as a whole | `pages/` + `tests/` | Add a "forgot password" page object |
| 14 | Listeners and logging | `utils/WebEventListener.java`, `log4j2.properties` | Set `logger.events.level = debug` |
| 15 | Reporting | `reports/ExtentReportListener.java`; second way: `reports/ExtentReporterNG.java` ([compare](laptop-files.md#more-ways-two-ways-to-build-the-extent-report)) | Open `target/extent-reports/extent-report.html`, then run `testng.xml` and open `extent-reporterng.html` |
| 16 | Groups and suites | `suites/regression.xml`, `suites/smoke.xml` | `./mvnw verify -Dgroups=smoke` |
| 17 | Retry | `listeners/RetryAnalyzer.java`, `LiveLoginPageTest` | Read why it is not global |
| 18 | Parallel execution | `suites/parallel.xml`, `-Pparallel` | `./mvnw verify -Pparallel` |
| 19 | Cross-browser | `suites/cross-browser.xml`, `TestBase.setUp(browser)` | Run it on the Grid |
| 20 | Docker and Selenium Grid | `docker-compose.yml` | `docker compose up -d`, open http://localhost:4444/ui |
| 21 | Testing a live site | `practice/AppUrls.java` (`site`), `tests/LiveLoginPageTest.java` | `./mvnw verify -Plive` |
| 22 | CI/CD | `.github/workflows/ci.yml` | Push a branch and read the run |
| 23 | Enterprise framework thinking | [Enterprise perspective](enterprise-notes.md) | Pick one "when not to use it" and argue it |
| 24 | Interview questions | [Interview preparation](interview-prep.md) | Answer them out loud |

## Topics this repo does not cover (and where they live)

Frames, windows, alerts, JavaScript execution, Shadow DOM, tables and file upload are covered step by step in the Selenium_Maven and TestNG_Maven learning repos. API testing is in RestAssuredFramework_Project. This repo focuses on how those pieces become a framework.
