# project-selenium-testng-hybrid

[![CI](https://github.com/logeshlodi/project-selenium-testng-hybrid/actions/workflows/ci.yml/badge.svg)](https://github.com/logeshlodi/project-selenium-testng-hybrid/actions/workflows/ci.yml)
![Java 21 | 25](https://img.shields.io/badge/Java-21%20%7C%2025-blue)
![Selenium 4.55](https://img.shields.io/badge/Selenium-4.55-43B02A)
![TestNG 7.13](https://img.shields.io/badge/TestNG-7.13-orange)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

A learning project for a **hybrid Selenium test automation framework**: Page Object Model, TestNG, test data from Excel (Apache POI), ExtentReports and a WebDriver event listener. It started in 2021 as an automation of the nopCommerce admin login and was modernized in December 2026 (since then the tests use the OrangeHRM demo and the Tricentis Demo Web Shop, see [Sites under test](#sites-under-test)) while keeping its original shape, so it still reads like the classic `TestBase` framework many teams start with, done the way it is done today.

Every changed class explains in its Javadoc **what changed and why**.

## What you learn here

- How a small in-house framework is split: `src/main/java` holds the framework, `src/test/java` the tests.
- Page objects with PageFactory, explicit waits and fluent methods.
- Data-driven tests from Excel with TestNG data providers.
- Reporting with ExtentReports 5, logging with Log4j 2, a Selenium 4 `WebDriverListener`.
- Configuration from a file, overridden by `-D` flags or environment variables, then checked as typed settings that fail fast with one clear message.
- Test data from a factory: realistic made-up customers (Datafaker), unique safe e-mail addresses, a seed to repeat a run's data.
- Groups (smoke, regression), soft assertions, retry, parallel and cross-browser runs, Selenium Grid in Docker, CI with GitHub Actions.
- A page object and a test for every common web control (Dec 2026): inputs, dropdowns (native, multi, custom, autocomplete), alerts, frames, windows, shadow DOM, drag and drop, sliders, upload and download, tables (static, sortable, paginated), waits, date picker, tooltips, modals, hover, right- and double-click, keys, scrolling, logins, cookies, local storage, screenshots, broken links and images, geolocation. See [docs/controls.md](docs/controls.md).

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
| Datafaker | 3.0.0 | Made-up test data in `CustomerFactory` |
| Log4j 2 | 2.26.1 | Logging |
| Selenium Grid | 4.55.0 Docker images | Remote and cross-browser runs |

## Architecture

```mermaid
flowchart LR
    T[Tests<br/>io.github.logeshlodi.hybrid.tests] --> B[TestBase]
    T --> P[Page objects<br/>LoginPage, HomePage, SignupPage]
    T --> D[LoginDataProviders<br/>Excel data providers]
    B --> F[DriverFactory<br/>ThreadLocal driver]
    F --> L[WebEventListener]
    F --> G{driver.target: local browser<br/>or Selenium Grid}
    P --> BP[BasePage<br/>explicit waits]
    D --> X[ExcelReader<br/>Apache POI]
    B --> R[ExtentReportListener<br/>ExtentReports 5]
    C[Config<br/>file, -D, env] --> S[Settings<br/>typed, checked]
    S --> F
    S --> BP
    T --> CF[CustomerFactory<br/>Datafaker data]
```

## Folder structure

```
project-selenium-testng-hybrid/                 repository root, the Maven project
  pom.xml, mvnw, mvnw.cmd           build (Maven wrapper, no Maven install needed)
  suites/                           suite files: regression (all), smoke, parallel, cross-browser, extent-reporterng, controls
  docker-compose.yml                Selenium Grid: hub + Chrome, Firefox, Edge nodes
  src/main/java/io/github/logeshlodi/hybrid/
    config/Config                   settings: config.properties, -D flags, env vars
    config/Settings                 the same settings typed and checked; target local or grid
    driver/DriverFactory            one browser per thread, local or Grid
    base/TestBase                   browser before each test, closed after
    pages/                          BasePage, LoginPage, HomePage, SignupPage
    pages/controls/                 one page object per practice page of the controls examples
    model/Customer                  test data with a Builder
    listeners/RetryAnalyzer         opt-in retry
    reports/                        ExtentManager, ExtentReportListener
    testdata/ExcelReader            read and write .xlsx
    testdata/CustomerFactory        made-up signup data (Datafaker), seedable
    utils/                          TestUtils (screenshots), WebEventListener
  src/main/resources/               config.properties, log4j2.properties
  src/test/java/io/github/logeshlodi/hybrid/
    tests/                          LoginPageTest, SignupPageTest, LiveLoginPageTest
    tests/controls/                 every common control (live sites), see docs/controls.md
    dataproviders/                  LoginDataProviders (Excel data providers)
    practice/                       PracticeSite (local web server), AppUrls
    config/, testdata/, utils/      framework unit tests (no browser)
  src/test/resources/
    testdata/login-data.xlsx        ValidLogin and InvalidLogin sheets
    practice-site/                  offline copies of the pages under test
docs/                               learning roadmap, interview prep, guides, report
```

## Prerequisites

- JDK 21 or newer (`java -version`). No Maven install needed.
- Chrome, Firefox or Edge. Selenium Manager downloads the matching driver.
- Optional: Docker, for Selenium Grid.

## Running tests

All commands run from the `project-selenium-testng-hybrid` folder. On Windows use `mvnw.cmd` instead of `./mvnw`.

| What | Command |
|---|---|
| Every browser test on the live practice sites | `./mvnw verify -Plive` |
| Everything offline (framework + browser tests on the local copies) | `./mvnw verify` |
| Without a window | `./mvnw verify -Dheadless=true` |
| No browser on the machine | `./mvnw verify -Pno-browser` |
| Another browser | `./mvnw verify -Dbrowser=firefox` (or `edge`, `safari`) |
| One class / one method | `./mvnw test -Dtest=LoginPageTest` / `-Dtest=LoginPageTest#loginPageHasTheStoreTitle` |
| A group | `./mvnw verify -Dgroups=smoke` |
| In parallel | `./mvnw verify -Pparallel` |
| A suite file | `./mvnw test-compile exec:exec -Dsuite=suites/smoke.xml` |
| Every control example (live sites) | `./mvnw verify -Plive -Dgroups=controls` or `./mvnw test-compile exec:exec -Dsuite=suites/controls.xml` |
| Only the end-of-run ExtentReporterNG report | `./mvnw test-compile exec:exec -Dsuite=suites/extent-reporterng.xml` |
| On Selenium Grid | `docker compose up -d` then `./mvnw verify -Ddriver.target=grid -Dgrid.url=http://localhost:4444` (a `grid.url` alone also means grid) |
| Cross-browser suite on the Grid | `GRID_URL=http://localhost:4444 ./mvnw test-compile exec:exec -Dsuite=suites/cross-browser.xml` |

`exec:exec` starts a separate Java process, so pass settings to it as environment variables (`BROWSER=firefox`, `HEADLESS=true`, `GRID_URL=...`), not `-D` flags.

`-Plive` (or `-Dsite=live`) also works with a suite file: `./mvnw -Plive test-compile exec:exec -Dsuite=suites/regression.xml`.

## Sites under test

Every browser test runs on a public practice site with `-Plive`, and on a local copy of that page by default. The local copies are served by the tests themselves on `127.0.0.1` with the same names, ids, classes and messages, so the everyday build needs no internet and is never broken by a site outside the project. CI runs both: the blocking jobs use the local copies, the `live` job runs every browser test on the live sites (it cannot block a merge, and it fails when a test is skipped).

| Test class | Live site (`-Plive`) | Local copy |
|---|---|---|
| `LoginPageTest` (title, Excel logins, error messages) | [OrangeHRM demo](https://opensource-demo.orangehrmlive.com/) login and dashboard | `practice-site/admin/` |
| `SignupPageTest` (factory data, soft assertions) | [Tricentis Demo Web Shop](https://demowebshop.tricentis.com/register) register form | `practice-site/store/register.html` |
| `LiveLoginPageTest` (config login, skip on a bot check, retry) | OrangeHRM demo only | none |
| `tests/controls/*` (every common control: forms, dropdowns, alerts, frames, windows, shadow DOM, drag and drop, files, tables, waits, widgets, cookies, screenshots, location; see [docs/controls.md](docs/controls.md)) | the-internet, selenium.dev test pages, jQuery UI demos, LetCode, Test Pages | none (live only) |

Why these sites (December 2026): the project was written for the nopCommerce admin demo (admin-demo.nopcommerce.com) and nopCommerce's register page. Both now show every CI browser a Cloudflare "Just a moment..." page, so the live tests were skipped on every run and nothing really ran on a live site. The OrangeHRM demo is the best-known public admin-panel practice site and prints its demo login (Admin / admin123) on its login page; the Demo Web Shop runs on nopCommerce, so the register form kept its ids. `aCompleteFormRegisters` creates a practice account on the Demo Web Shop with a new made-up `@example.com` address each run.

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
| `driver.target` | empty | `local` or `grid`; empty means grid when `grid.url` is set |
| `grid.url` | empty | Selenium Grid or cloud hub URL |
| `explicit.wait.seconds` | `10` | Explicit wait timeout |
| `page.load.timeout.seconds` | `30` | Page load timeout |
| `retry.max` | `1` | Retries for tests that use `RetryAnalyzer` |
| `data.seed` | empty | Seed for `CustomerFactory`; empty picks one and logs it |
| `extent.report.path` | `target/extent-reports/extent-report.html` | Report file |
| `site` | `local` | `local` copies or `live` sites (`-Plive` sets `live`) |
| `live.login.url`, `live.register.url` | OrangeHRM demo, Demo Web Shop | Live sites |
| `app.username`, `app.password` | `Admin` / `admin123` | `LiveLoginPageTest` (the OrangeHRM demo prints this login publicly) |

Real projects keep passwords out of the repository: pass them as `APP_PASSWORD` from a CI secret or a vault.

`Settings` reads these keys as types before a browser starts. A typo stops the run at once with every problem listed, for example `-Dbrowser=chorme -Dheadless=yes` gives "The settings have 2 problem(s)" and names both.

## IDE setup

- **IntelliJ IDEA:** File > Open > the `project-selenium-testng-hybrid` folder (it imports `pom.xml`). Run a test with the gutter icon or right-click a `testng*.xml` file.
- **Eclipse:** File > Import > Existing Maven Projects, then install the TestNG plugin. Eclipse files are no longer committed; Eclipse creates them from `pom.xml`.
- **VS Code:** open the folder and install the recommended extensions (`.vscode/extensions.json`).

## Documentation

- [Learning roadmap](docs/learning-roadmap.md): the topics in order, with the file to read for each.
- [Interview preparation](docs/interview-prep.md): questions from beginner to advanced, scenarios, common mistakes.
- [How to explain this repo in an interview](docs/interview-prep.md#how-to-explain-this-repo-in-an-interview): a two-minute walkthrough of the framework's layers, design choices, one problem solved, follow-up questions.
- [Enterprise perspective](docs/enterprise-notes.md): why teams use each pattern, when not to, trade-offs.
- [Execution guide](docs/execution-guide.md): setup, commands, CI, Docker, troubleshooting.
- [Validation report](docs/validation-report.md): what was checked, file-by-file changes, scores, risks.
- [Controls](docs/controls.md): one example of every common web control, with its site.
- [Laptop files](docs/laptop-files.md): the earlier laptop work, and the second way to build the Extent report.
- [Changelog](CHANGELOG.md) with migration notes.

## Future enhancements

- API tests for the same store with REST Assured, and API-based login to speed up UI tests.
- Allure as a second report, visual comparison, accessibility checks with axe.
- A cloud grid profile (BrowserStack, Sauce Labs or LambdaTest) driven by `grid.url` and secrets.

## Contributing and security

See [CONTRIBUTING.md](CONTRIBUTING.md) and [SECURITY.md](SECURITY.md).

## Credits

The typed settings with a local or Grid target, and the Datafaker data factory, follow ideas from the
bookmarked [selenium-java-lean-test-architecture](https://github.com/eliasnogueira/selenium-java-lean-test-architecture)
by Elias Nogueira (MIT licence). The code here was written fresh for this project.

## License

[MIT](LICENSE). Copyright (c) 2026 Logesh.
