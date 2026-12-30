# Changelog

## Unreleased

### Interview notes (December 29, 2026)
- `docs/interview-prep.md`: new section "How to explain this repo in an interview" (two-minute answer walking through the config, driver, page, test, reporting and CI layers; design choices; one problem solved; follow-up questions; improvements), linked from the README.

### Added
- Controls examples: a page object (`pages/controls/`, 29 classes) and tests (`tests/controls/`, 9
  classes, 53 test runs) for every common web control and browser feature, on the-internet,
  Selenium's test pages, jQuery UI demos, LetCode and Test Pages. Excel data in
  `controls-data.xlsx` (`ControlDataProviders`, checked by `ControlDataProvidersTest`), site
  addresses in `config.properties` (`ControlUrls`), CDP features in `utils/BrowserFeatures`, a
  `suites/controls.xml` suite and [docs/controls.md](docs/controls.md). They are in groups `live` and
  `controls`, so CI's live job runs them; the offline build is unchanged.
- `config/Settings`: the settings as types (browser enum, durations, a checked Grid URL), read before a
  browser starts; every problem is reported at once. New `driver.target` key (`local` or `grid`); a
  `grid.url` alone still means grid. `DriverFactory` and `BasePage` use it. `SettingsTest` covers it.
- `testdata/CustomerFactory` with Datafaker 3.0.0: valid, mismatched-password and blank customers,
  unique `example.com` addresses, and a seed (`data.seed`, logged each run) to repeat the data.
  `SignupPageTest` uses it; `CustomerFactoryTest` covers it.
- Roadmap steps 3b and 10b and interview questions on typed settings, targets and test data.
  Ideas from the bookmarked selenium-java-lean-test-architecture by Elias Nogueira (MIT), credited
  in the README.

### Restored from the old version
- `suites/extent-reporterng.xml`: the old reports suite (`com/qa/ExtendsRep/testng.xml`) that starts the
  login tests with the ExtentReporterNG listener, one at a time. CI runs it and checks the report.
- `priority = 1` / `priority = 2` on the two original login tests (title, then login), to show how
  TestNG orders methods. The tests still do not depend on each other.
- `WebEventListener` lists every kind of event the old listener had (find, type, back and forward,
  refresh, scripts, alerts, window switches, reading text, screenshots), with their Selenium 4 names.

- Renamed to the naming convention shared by all the learning repos: base package
  `io.github.logeshlodi.hybrid` (was `com.qa`), `testcase` is now `tests` and `util` is now `utils`,
  `TestUtil` is now `TestUtils` and `DataReader` is now `LoginDataProviders`, suite files moved to
  `suites/` (`testng.xml` is now `suites/regression.xml`, plus `smoke.xml`, `parallel.xml` and
  `cross-browser.xml`), the test data is `login-data.xlsx`, `docs/enterprise-perspective.md` is now
  `docs/enterprise-notes.md`, and the artifactId is `project-selenium-testng-hybrid`. Behaviour and
  the tests CI runs are unchanged.

## Live practice sites (December 2026)

- The nopCommerce admin demo and storefront show every CI browser a Cloudflare "Just a moment..."
  check, so the live job passed with both of its tests skipped and no test ever ran on a live site.
- The admin login and dashboard (`LoginPage`, `HomePage`, `LoginPageTest`, `LiveLoginPageTest`) moved to
  the OrangeHRM open-source demo; `LoginData.xlsx` holds its published demo login and its messages.
- The register form (`SignupPage`, `SignupPageTest`) moved to the Tricentis Demo Web Shop, a nopCommerce
  shop with the same ids; `Customer` lost `company` and `newsletter`, which that form does not have.
- Every browser test is now in both the `local` and the `live` group; the `site` setting (`-Plive`
  sets `live`) picks the live site or the local copy, and the local copies mirror the new live pages.
- The CI live job runs every browser test on the live sites, lists each test in the job summary and
  fails when a test is skipped.

## Laptop files brought in (December 2026)

- `reports/ExtentReporterNG` from the `laptop-files` branch (ExtentReports 5, `IReporter`) kept as a
  second way to build the Extent report, attached in `testng.xml`, with `ExtentReporterNGTest`.
- `docs/laptop-files.md` records every file of the laptop commit and where it went.
- CI checks that the classic suite run writes both Extent reports (`suite-report.html` from the listener and
  `extent-reporterng.html` from `ExtentReporterNG`) with entries for the suite's tests.
- Edge starts with `--no-first-run --no-default-browser-check --disable-dev-shm-usage`, so a test's fresh profile
  skips Edge's first-run setup and shared memory does not depend on a small `/dev/shm`.
- The Linux Edge CI job starts Edge once before the tests. On a fresh runner the first Edge start was sometimes
  very slow and that first browser then timed out on its first page ("Timed out receiving message from
  renderer"), on master too; later starts were fast. The job also keeps the msedgedriver and Edge log and prints
  it on failure. New `browser.args` setting (`BROWSER_ARGS`) adds browser arguments without a code change.

## Project folder flattened (December 2026)

- The project files moved from the `Testautomationdemo/` subfolder to the repository root, so a clone opens
  straight into the project. CI, Dependabot, ignore rules and docs now use root paths.

## 2.0.0 (December 2026): modernization

Done in three pull requests: phase 1 foundation (#11), phase 2 learning modules (#12), phase 3 documentation.

### Added
- Maven wrapper (Maven 3.10.3), Java 21 release with CI on 21 and 25.
- `com.qa.config.Config`, `com.qa.driver.DriverFactory` (ThreadLocal, headless, Grid, Chrome/Firefox/Edge/Safari), `pages.BasePage`.
- Practice copies of the nopCommerce admin login, dashboard and register pages, served in-process by `practice.PracticeSite`.
- `SignupPage`, `model.Customer` (Builder), soft assertions, smoke and regression groups, `listeners.RetryAnalyzer`.
- Suite files: `testng-smoke.xml`, `testng-parallel.xml`, `testng-crossbrowser.xml`; `-Pparallel`, `-Pno-browser`, `-Plive` profiles.
- `docker-compose.yml` (Selenium Grid 4.55: hub, Chrome, Firefox, Edge).
- Framework unit tests for `Config`, `ExcelReader` and `TestUtil`.
- GitHub Actions (OS, Java and browser matrix, suite files, parallel, Grid, live), Dependabot, issue and PR templates, CODEOWNERS, SECURITY, CONTRIBUTING, `.gitattributes`, `.editorconfig`, VS Code settings.
- README, learning roadmap, interview prep, enterprise notes, execution guide, validation report.
- MIT licence.

### Changed
- Selenium 4.19.1 to 4.55.0, TestNG 7.9.0 to 7.13.0 (run through the JUnit Platform), ExtentReports 2.41.2 (com.relevantcodes) to 5.1.2 (com.aventstack), Apache POI 5.4.0 to 6.0.1, Surefire 3.2.5 to 3.7.0, assertions to AssertJ 3.27.7, logging to Log4j 2.26.1.
- `Testbase` became `TestBase` (no static driver or properties; setup runs as `@BeforeMethod`).
- `ExtentReporterNG` (an end-of-run `IReporter`) became `ExtentReportListener` (an `ITestListener` with screenshots).
- `ExelReader` became `ExcelReader` (same methods, `DataFormatter`, try-with-resources, `readRows`).
- Packages renamed to lower case: `com.qa.ExtendsRep` to `com.qa.reports`, `com.qa.utill` to `com.qa.util`, `com.qa.Exceldata` to `com.qa.dataproviders`.
- `config.properties` moved to `src/main/resources`; test data to `src/test/resources/testdata/LoginData.xlsx`.
- Tests no longer use `priority`; each starts its own browser.

### Fixed
- Config, Excel and chromedriver paths pointed at a `D:` drive.
- `LoginPage.login()` clicked Submit without typing (the typing was commented out).
- `WebEventListener` used Selenium 3 method names, so no event ever fired, and it was never registered.
- `browsername` was read but Chrome was always started.
- `ExelReader` date text ("March" came out as month "21"), booleans always returned "", streams left open on errors.
- Surefire pointed at `TestNG.xml`, but the file is `testng.xml`.
- `assertEquals` had expected and actual swapped.
- The dashboard title check expected "Your store. Login"; the live demo now says "nopCommerce demo store. Login".

### Removed
- Committed build output: `src/bin` (`.class` files and copies), `test-output/` (2021 TestNG reports).
- Eclipse `.classpath`, `.project`, `.settings` (also under `src/`).
- WebDriverManager, commons-io, poi-scratchpad, openxml4j 1.0-beta (unused or replaced).
- The old `ExcelUtil.xlsx`, which held a personal-looking password. It is still in the git history.

### Migration notes
- Run from the `Testautomationdemo` folder with `./mvnw verify`. The Extent report is `target/extent-reports/extent-report.html`.
- Extend `com.qa.base.TestBase` and create pages with `new LoginPage(driver())`.
- Override settings with `-Dkey=value` or environment variables instead of editing `config.properties`.
- Run suite files with `./mvnw test-compile exec:exec -Dsuite=...`; `./mvnw verify` selects tests by group.

## 1.x (2021 to 2024)
- Original version: TestBase, page objects, Excel data provider, ExtentReports 2 reporter and a WebDriver listener against the nopCommerce admin demo.
