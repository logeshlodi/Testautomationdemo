# Testautomationdemo

[![CI](https://github.com/logeshlodi/Testautomationdemo/actions/workflows/ci.yml/badge.svg)](https://github.com/logeshlodi/Testautomationdemo/actions/workflows/ci.yml)
![Java 21 | 25](https://img.shields.io/badge/Java-21%20%7C%2025-blue)
![Selenium 4.55](https://img.shields.io/badge/Selenium-4.55-43B02A)
![TestNG 7.13](https://img.shields.io/badge/TestNG-7.13-orange)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

A learning project for a **hybrid Selenium test automation framework**: Page Object Model, TestNG, test data from Excel (Apache POI), ExtentReports and a WebDriver event listener. It started in 2021 as an automation of the nopCommerce admin login and was modernized in December 2026 while keeping its original shape, so it still reads like the classic `TestBase` framework many teams start with, done the way it is done today.

Every changed class explains in its Javadoc **what changed and why**.

## What you learn here

- How a small in-house framework is split: `src/main/java` holds the framework, `src/test/java` the tests.
- Page objects with PageFactory, explicit waits and fluent methods.
- Data-driven tests from Excel with TestNG data providers.
- Reporting with ExtentReports 5, logging with Log4j 2, a Selenium 4 `WebDriverListener`.
- Configuration from a file, overridden by `-D` flags or environment variables.
- Groups (smoke, regression), soft assertions, retry, parallel and cross-browser runs, Selenium Grid in Docker, CI with GitHub Actions.

## Technology stack

| Tool | Version | Used for |
|---|---|---|
| Java | 21 (release), CI on 21 and 25 | Language |
| Maven | 3.10.3 via the wrapper (`./mvnw`) | Build |
| Selenium WebDriver | 4.55.0 (Selenium Manager finds drivers) | Browser automation |
| TestNG | 7.13.0 (+ testng-engine 1.1.0 for Surefire 3.7) | Test runner |
| ExtentReports | 5.1.2 | HTML report |
| Apache POI | 6.0.1 | Excel test data |
| AssertJ | 3.27.7 | Assertions, soft assertions |
| Log4j 2 | 2.26.1 | Logging |
| Selenium Grid | 4.55.0 Docker images | Remote and cross-browser runs |

## Architecture

```mermaid
flowchart LR
    T[Tests<br/>com.qa.testcase] --> B[TestBase]
    T --> P[Page objects<br/>LoginPage, HomePage, SignupPage]
    T --> D[DataReader<br/>Excel data providers]
    B --> F[DriverFactory<br/>ThreadLocal driver]
    F --> L[WebEventListener]
    F --> G{local browser<br/>or Selenium Grid}
    P --> BP[BasePage<br/>explicit waits]
    D --> X[ExcelReader<br/>Apache POI]
    B --> R[ExtentReportListener<br/>ExtentReports 5]
    C[Config<br/>file, -D, env] --> F
    C --> BP
```

## Folder structure

```
Testautomationdemo/                 repository root, the Maven project
  pom.xml, mvnw, mvnw.cmd           build (Maven wrapper, no Maven install needed)
  testng*.xml                       suite files: all, smoke, parallel, cross-browser
  docker-compose.yml                Selenium Grid: hub + Chrome, Firefox, Edge nodes
  src/main/java/com/qa/
    config/Config                   settings: config.properties, -D flags, env vars
    driver/DriverFactory            one browser per thread, local or Grid
    base/TestBase                   browser before each test, closed after
    pages/                          BasePage, LoginPage, HomePage, SignupPage
    model/Customer                  test data with a Builder
    listeners/RetryAnalyzer         opt-in retry
    reports/                        ExtentManager, ExtentReportListener
    testdata/ExcelReader            read and write .xlsx
    util/                           TestUtil (screenshots), WebEventListener
  src/main/resources/               config.properties, log4j2.properties
  src/test/java/com/qa/
    testcase/                       LoginPageTest, SignupPageTest, LiveLoginPageTest
    dataproviders/DataReader        Excel data providers
    practice/                       PracticeSite (local web server), AppUrls
    config/, testdata/, util/       framework unit tests (no browser)
  src/test/resources/
    testdata/LoginData.xlsx         ValidLogin and InvalidLogin sheets
    practice-site/                  offline copies of the pages under test
docs/                               learning roadmap, interview prep, guides, report
```

## Prerequisites

- JDK 21 or newer (`java -version`). No Maven install needed.
- Chrome, Firefox or Edge. Selenium Manager downloads the matching driver.
- Optional: Docker, for Selenium Grid.

## Running tests

All commands run from the `Testautomationdemo` folder. On Windows use `mvnw.cmd` instead of `./mvnw`.

| What | Command |
|---|---|
| Everything offline (framework + browser tests) | `./mvnw verify` |
| Without a window | `./mvnw verify -Dheadless=true` |
| No browser on the machine | `./mvnw verify -Pno-browser` |
| Another browser | `./mvnw verify -Dbrowser=firefox` (or `edge`, `safari`) |
| One class / one method | `./mvnw test -Dtest=LoginPageTest` / `-Dtest=LoginPageTest#loginPageHasTheStoreTitle` |
| A group | `./mvnw verify -Dgroups=smoke` |
| In parallel | `./mvnw verify -Pparallel` |
| Live nopCommerce demo | `./mvnw verify -Plive` |
| A suite file | `./mvnw test-compile exec:exec -Dsuite=testng-smoke.xml` |
| On Selenium Grid | `docker compose up -d` then `./mvnw verify -Dgrid.url=http://localhost:4444` |
| Cross-browser suite on the Grid | `GRID_URL=http://localhost:4444 ./mvnw test-compile exec:exec -Dsuite=testng-crossbrowser.xml` |

`exec:exec` starts a separate Java process, so pass settings to it as environment variables (`BROWSER=firefox`, `HEADLESS=true`, `GRID_URL=...`), not `-D` flags.

The local browser tests open a practice copy of the nopCommerce pages that the tests serve themselves on `127.0.0.1`. They need no internet. The live tests use the public demo, which sometimes answers automated browsers with a "verify you are human" page; the tests then skip with that reason.

## Reports and logs

- Extent report: `target/extent-reports/extent-report.html` (failures include a screenshot). Change it with `-Dextent.report.path=...`.
- TestNG/Surefire results: `target/surefire-reports/`; suite-file runs: `target/testng-output/`.
- Log file: `target/logs/test-automation.log`. Set `logger.events.level = debug` in `log4j2.properties` to see every click and navigation from `WebEventListener`.

## Configuration

`src/main/resources/config.properties` holds the defaults. Any key can be overridden with `-Dkey=value` or an environment variable in upper case with dots as underscores.

| Key | Default | Meaning |
|---|---|---|
| `browser` | `chrome` | chrome, firefox, edge or safari |
| `headless` | `false` | Run without a window |
| `grid.url` | empty | Selenium Grid or cloud hub URL |
| `explicit.wait.seconds` | `10` | Explicit wait timeout |
| `page.load.timeout.seconds` | `30` | Page load timeout |
| `retry.max` | `1` | Retries for tests that use `RetryAnalyzer` |
| `extent.report.path` | `target/extent-reports/extent-report.html` | Report file |
| `live.url`, `app.username`, `app.password` | nopCommerce demo | Live tests (the demo prints these defaults publicly) |

Real projects keep passwords out of the repository: pass them as `APP_PASSWORD` from a CI secret or a vault.

## IDE setup

- **IntelliJ IDEA:** File > Open > the `Testautomationdemo` folder (it imports `pom.xml`). Run a test with the gutter icon or right-click a `testng*.xml` file.
- **Eclipse:** File > Import > Existing Maven Projects, then install the TestNG plugin. Eclipse files are no longer committed; Eclipse creates them from `pom.xml`.
- **VS Code:** open the folder and install the recommended extensions (`.vscode/extensions.json`).

## Documentation

- [Learning roadmap](docs/learning-roadmap.md): the topics in order, with the file to read for each.
- [Interview preparation](docs/interview-prep.md): questions from beginner to advanced, scenarios, common mistakes.
- [Enterprise perspective](docs/enterprise-perspective.md): why teams use each pattern, when not to, trade-offs.
- [Execution guide](docs/execution-guide.md): setup, commands, CI, Docker, troubleshooting.
- [Validation report](docs/validation-report.md): what was checked, file-by-file changes, scores, risks.
- [Laptop files](docs/laptop-files.md): the earlier laptop work, and the second way to build the Extent report.
- [Changelog](CHANGELOG.md) with migration notes.

## Future enhancements

- API tests for the same store with REST Assured, and API-based login to speed up UI tests.
- Allure as a second report, visual comparison, accessibility checks with axe.
- A cloud grid profile (BrowserStack, Sauce Labs or LambdaTest) driven by `grid.url` and secrets.

## Contributing and security

See [CONTRIBUTING.md](CONTRIBUTING.md) and [SECURITY.md](SECURITY.md).

## License

[MIT](LICENSE). Copyright (c) 2026 Logesh.
