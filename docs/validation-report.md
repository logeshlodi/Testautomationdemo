# Validation report

December 2026 modernization of Testautomationdemo (PRs #11, #12 and the phase 3 docs PR).

Paths and class names here are as they were then. The later renames to the shared naming
convention (`com.qa` to `io.github.logeshlodi.hybrid`, suite files into `suites/`) are in the CHANGELOG.

## Executive summary

| Measure | Before (master 7e77909) | After |
|---|---|---|
| Overall score | 28/100 | 88/100 |
| Learning quality | 4/10: few topics, no explanations | 9/10: 24-step roadmap, every class explains its changes |
| Enterprise readiness | 2/10: one machine only, static driver | 8/10: config, ThreadLocal driver, Grid, CI matrix |
| Interview readiness | 3/10 | 9/10: interview guide per topic |
| Code quality | 3/10: dead code, swallowed errors, bugs | 9/10: lint clean, no static state |
| Maintainability | 3/10 | 9/10: Dependabot, CI, docs |
| Documentation | 0/10: no README | 9/10 |

Scores are a reviewer's judgement against the goals of the modernization prompt, not a tool's output.

**Runs out of the box:** before, no. It needed `D:\` paths, and the login test passed only because it never typed. After, `./mvnw verify` runs 18 tests on any machine with Java 21+ and a browser, offline.

## How it was validated

| Check | Where | Result |
|---|---|---|
| Framework tests only (`-Pno-browser`) | JDK 25, this machine | 8 of 8 pass |
| Full build, Chrome | JDK 25, Selenium Grid 4.55 in Docker | 18 of 18 pass |
| Full build, Firefox and Edge | same Grid | 18 of 18 pass each |
| `-Pparallel` | same Grid | 18 of 18 pass |
| Suite files | same Grid | `testng.xml` 10/10, `testng-smoke.xml` 4/4, `testng-parallel.xml` 10/10, `testng-crossbrowser.xml` 12/12 |
| Failure reporting | scratch failing test, not committed | failure and screenshot in the Extent report |
| CI (GitHub Actions) | Ubuntu + Windows, Java 21 + 25, Chrome, Firefox, Edge, parallel, Grid | all green on the PRs |
| Live nopCommerce demo | CI live job | the demo page is online (checked Dec 23, 2026) but answered CI's headless browser with a verification page; both live tests skip with that reason |
| Live practice sites (Dec 26, 2026) | CI live job, `-Plive` | the flows moved to the OrangeHRM demo and the Tricentis Demo Web Shop; every browser test runs there, nothing skipped (see the PR "Make every example run on its live site") |

What could not be validated on Dec 23: the live login against the real nopCommerce demo, because of its bot check. Since Dec 26 the same flows run on live practice sites that CI can reach. Safari was not run (no macOS runner in the matrix).

## File-by-file review

| File | Purpose | Problems found | Change and reason | Breaking? |
|---|---|---|---|---|
| `pom.xml` | Build | Java 8, Surefire pointed at `TestNG.xml` (file is lower case), unused and ancient deps (openxml4j 1.0-beta), name "TestNG_Maven", FIXME url | Java 21 release, current versions, Surefire 3.7 + testng-engine, exec plugin for suites, enforcer, profiles | Needs Java 21+ |
| `base/Testbase.java` to `TestBase.java` | Browser lifecycle | static driver and props, D:\ config path, `System.setProperty` with a D:\ chromedriver, `TimeUnit` waits, implicit wait, ignored `browsername`, swallowed exceptions | Driver from `DriverFactory`, `@BeforeMethod/@AfterMethod(alwaysRun)`, `@Parameters("browser")`, Extent listener | Tests call `driver()` instead of the static field |
| `config/config.properties` | Settings | Wrong folder (src/main/java), typo key `passsword`, D:\ loader | Moved to resources, documented keys, overridable | Key names changed |
| `config/Config.java` (new) | Settings access | - | `-D` / env / file lookup | - |
| `driver/DriverFactory.java` (new) | Browser creation | - | ThreadLocal, 4 browsers, headless, Grid, listener decoration | - |
| `pages/LoginPage.java` | Login page | Extended Testbase, typing commented out, xpath for ids | Driver injected, types, fluent returns, error message | Constructor takes a driver |
| `pages/HomePage.java` | Dashboard | Empty class | News card locator moved in from the test, logout | - |
| `pages/SignupPage.java` | Register page | Empty class | Full page object with radios, checkbox, errors | - |
| `pages/BasePage.java` (new) | Shared page code | - | Explicit waits, safe actions | - |
| `model/Customer.java` (new) | Test data | - | Record with Builder | - |
| `utill/TestUtil.java` to `util/TestUtil.java` | Helpers | Extended Testbase, commons-io, wait constants | Driver as a parameter, `Files.copy`, target/screenshots | Package renamed |
| `utill/WebEventListener.java` to `util/` | Event logging | Selenium 3 method names (never called), never registered, System.out, empty TODO stubs | Real Selenium 4 hooks, registered, Log4j, no typed values logged | Package renamed |
| `ExtendsRep/ExtentReporterNG.java` to `reports/ExtentReportListener.java` | Report | ExtentReports 2.x (unmaintained), end-of-run only | Extent 5 `ITestListener`, screenshots, masked data, retry marks | Report path is now under target/ |
| `reports/ExtentManager.java` (new) | Report holder | - | Thread-safe lazy singleton | - |
| `ExtendsRep/testng.xml` | Suite with listener | Duplicate of root suite | Merged into root `testng.xml` | Removed |
| `testdata/ExelReader.java` to `ExcelReader.java` | Excel access | String compare of cell types, date bug, booleans lost, leaked streams, commented-out code | `DataFormatter`, try-with-resources, `AutoCloseable`, `readRows` | Class renamed; errors throw instead of returning text |
| `testdata/ExcelUtil.xlsx` | Test data | Personal-looking password, inside src/main/java | Replaced by `src/test/resources/testdata/LoginData.xlsx` with demo values | File renamed |
| `Exceldata/DataReader.java` to `dataproviders/` | Data provider | D:\ path, NPE after a swallowed error | Classpath file, shared `@DataProvider`s | Package renamed |
| `testcase/LoginPageTest.java` | Tests | `priority` ordering, swapped assert args, depended on static driver | Independent tests, AssertJ, new invalid-login test | - |
| `testcase/LiveLoginPageTest.java`, `SignupPageTest.java` (new) | Tests | - | Live demo with clear skip, signup with soft asserts | - |
| `practice/*`, `practice-site/*` (new) | Offline app copy | - | In-process server, same ids as nopCommerce | - |
| `testng.xml` + 3 new suite files | Suites | Pointed at one class, no listener | All, smoke, parallel, cross-browser | - |
| `src/bin/**`, `test-output/**`, Eclipse files | Build output, IDE | Committed `.class` files and 2021 reports | Removed, ignored | - |
| `.gitignore` | Ignore rules | Only `/bin/`, `/target/` | Build, report, IDE and OS files | - |
| `.github/**`, `docker-compose.yml`, docs, community files (new) | CI, Grid, docs | No CI, README or policies | Added | - |

## Dependency report

| Dependency | Before | After |
|---|---|---|
| Java | 1.8 | 21 release (CI 21 and 25) |
| Maven | system | wrapper 3.10.3 |
| selenium-java | 4.19.1 | 4.55.0 |
| testng | 7.9.0 | 7.13.0 |
| extentreports | com.relevantcodes 2.41.2 | com.aventstack 5.1.2 |
| poi, poi-ooxml | 5.4.0 | poi-ooxml 6.0.1 (brings poi) |
| maven-surefire-plugin | 3.2.5 | 3.7.0 (+ testng-engine 1.1.0) |
| assertj-core | - | 3.27.7 |
| log4j | - (1.2.17 removed earlier) | 2.26.1 (api, core, slf4j2-impl) |
| webdrivermanager | 6.1.0, unused | removed (Selenium Manager finds drivers) |
| commons-io | 2.18.0, one file copy | removed (`java.nio.file.Files`) |
| poi-scratchpad | 5.4.0, unused | removed |
| openxml4j | 1.0-beta, unused and obsolete | removed |

Deprecated APIs replaced: `TimeUnit` timeouts (now `Duration`), Selenium 3 listener methods, `org.testng.Assert` (now AssertJ), ExtentReports 2 API.

## Code quality report

- **Duplicate code:** the two `getCellData` methods shared 40 lines of cell handling; now one formatter call. Wait-and-act code lives once in `BasePage`.
- **Complexity:** largest method is `SignupPage.register` (form fill, about 20 lines).
- **Naming:** packages are lower case; misspelt `ExelReader` and `utill` fixed; test names describe behaviour.
- **Test quality:** tests are independent, each with its own browser; positive and negative data rows; framework classes have unit tests.
- **Coverage observations:** login, dashboard and signup flows are covered offline; logout and the live dashboard are covered only lightly.
- **Lint:** compiles with `-Xlint:all` (except `this-escape`, explained in the pom) without warnings.

## Compatibility report

| Item | Supported |
|---|---|
| Java | 21 and newer (tested 21 and 25) |
| Maven | 3.9+ (wrapper uses 3.10.3) |
| Gradle | not used |
| Node | not used |
| Browsers | Chrome, Firefox, Edge (tested); Safari supported by `DriverFactory`, not tested |
| OS | Linux and Windows (tested in CI); macOS expected to work |

## Risk report

- **High:** the old Excel file with a personal-looking password is still in the git history, which is public. If it is a real password, change it wherever it is used. Removing it from history needs a history rewrite and a force push, which is the owner's decision.
- **Medium:** a public practice site can add a bot check or change its pages (the nopCommerce demo did). The live job now fails on a skip, so that shows up; the local copies can drift from the live pages, and the live job is the check.
- **Medium:** Docker host networking for the Grid works on Linux and recent Docker Desktop only.
- **Low:** Excel files are binary and hard to review in pull requests.
- **Low:** AssertJ soft assertions trigger a JDK 25 `Unsafe` warning from Byte Buddy (harmless today).

## Future improvements

- **High:** decide on the history clean-up for the old Excel file.
- **Medium:** API login with REST Assured to speed up UI tests; Allure report; a cloud Grid profile using secrets.
- **Nice to have:** visual and accessibility checks, a Page Component example for the admin menu, JSON or CSV data provider next to Excel.

## Restored from the old version (December 2026)

A file-by-file check of the last commit before the modernization (`21f3a4c`) and the `laptop-files`
branch against `main` found three things the rewrite had dropped. They are back and run in CI.

| Old item | Now |
| --- | --- |
| `src/main/java/com/qa/ExtendsRep/testng.xml` (suite that starts the tests with the ExtentReporterNG listener, `parallel="none"`) | `suites/extent-reporterng.xml`, run by the CI "Parallel run" job, which checks the report |
| `priority=1` / `priority=2` on `To_Verify_the_valid_Url` and `To_Verify_the_valid_Login` | Same priorities on `LoginPageTest.loginPageHasTheStoreTitle` and `validLoginOpensTheDashboard` |
| `utill/WebEventListener` hooks for forward, refresh, scripts, alerts, window switches, getText and screenshots | The same events in `utils/WebEventListener`, with their Selenium 4 `WebDriverListener` names |

Deliberately not restored: `config/config.properties` and `testdata/ExcelUtil.xlsx` values (the
workbook held a personal password and a trial-site password; `login-data.xlsx` holds only public demo
logins), the `D:\` driver and file paths, implicit waits and `deleteAllCookies()` (every test starts a
new browser), compiled classes in `src/bin` and `target`, `test-output/`, and Eclipse files. Everything
else (both login tests, the Excel reader and its data provider, `TestUtil` screenshots, the page
objects, both suite files' run options) is on `main`.

