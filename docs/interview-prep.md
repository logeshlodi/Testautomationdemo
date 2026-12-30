# Interview preparation

Questions follow the topics of this framework. Short model answers are given; say them in your own words and point to the file in this repo that shows it.

## How to explain this repo in an interview

Use this when the interviewer says "walk me through your framework". Open the files as you talk.

**Two-minute answer**

"This is a hybrid Selenium framework in Java. It started in 2021 as an automation of a nopCommerce admin login, and I modernized it in December 2026 while keeping the classic `TestBase` shape. It is a learning and portfolio repo, not a company project. The stack is Java 21 (CI also runs 25), Maven 3.10.3 through the wrapper, Selenium 4.55.0, TestNG 7.13.0, Apache POI 6.0.1, ExtentReports 5.1.2 and Log4j 2.26.1. The framework is in `src/main/java` and the tests in `src/test/java`. Config is `config/Config`, which reads `config.properties`, then `-D` flags or environment variables, and `config/Settings`, which checks them as types before a browser starts. The driver layer is `driver/DriverFactory`, one browser per thread, local or Selenium Grid. Pages extend `BasePage`, which holds the explicit waits. Tests extend `TestBase` and get data from Excel through `LoginDataProviders` or from `CustomerFactory`. Reporting is `ExtentReportListener`, with a screenshot on failure. By default `./mvnw verify` runs every browser test against local copies of the pages, served on `127.0.0.1`, so it needs no internet. CI runs a matrix of Chrome, Firefox and Edge on Linux and Windows, a parallel job, a Docker Grid job and a live job on the real sites. It shows I can modernize an old framework without changing how a team uses it."

**Design choices and why**

- `DriverFactory` keeps the driver in a `ThreadLocal`. The old `public static WebDriver` shared one browser between parallel tests. The cost: pages take the driver in their constructor.
- `config/Settings` fails fast: a typo such as `-Dbrowser=chorme` stops the run with every problem listed.
- Local copies of the pages in `src/test/resources/practice-site/` keep the blocking build deterministic. The trade-off is keeping them in step with the live pages.
- `LiveLoginPageTest` throws a `SkipException` when the demo shows a bot check, and the CI live job fails on any skip, so "not tested" is never read as "passed".
- `listeners/RetryAnalyzer` is opt-in per test (`retry.max`, default 1), so retries cannot hide real failures across the whole suite.

**One problem I solved**

- **Situation:** the nopCommerce admin demo and storefront showed every CI browser a Cloudflare "Just a moment..." check.
- **Task:** the live job was passing with both tests skipped, so nothing was really tested on a live site.
- **Action:** I moved the login and dashboard to the OrangeHRM demo and the register form to the Tricentis Demo Web Shop (a nopCommerce shop with the same ids), and made the live job fail on a skip.
- **Result:** every browser test now runs on a live site with nothing skipped (CHANGELOG "Live practice sites", [validation-report.md](validation-report.md)).

**Follow-up questions to expect**

- *How do you run on Selenium Grid?* `docker compose up -d`, then `-Ddriver.target=grid -Dgrid.url=http://localhost:4444`. CI does this in the Grid job (`docker-compose.yml`).
- *Where do passwords come from?* Defaults are only the public demo login. Any key can be overridden by an environment variable, so a real project passes `APP_PASSWORD` from a CI secret (`Config`).
- *How is test data repeatable?* `CustomerFactory` logs its seed; set `data.seed` to get the same customers again.
- *Why are there two Extent reports?* `ExtentReportListener` writes per test; `ExtentReporterNG` is the old end-of-run `IReporter`, kept from the laptop files and checked in CI.

**If they ask what you would improve**

- API tests for the same store with REST Assured, and an API login to speed up the UI tests.
- Allure as a second report, visual comparison and accessibility checks with axe.
- A cloud grid profile driven by `grid.url` and secrets (README "Future enhancements").

## 1. Page Object Model and PageFactory

**Beginner**
- *What is the Page Object Model?* One class per page (or component) that holds its locators and the actions a user can do there. Tests call `loginPage.login(user, pwd)` instead of finding elements themselves.
- *What does `PageFactory.initElements` do?* It fills `@FindBy` fields with proxies that look the element up each time the field is used.

**Intermediate**
- *Why should a page object not extend the test base class?* A page is not a test. Inheriting from it was a way to reach a static driver; passing the driver in the constructor makes the dependency visible and works in parallel (`LoginPage`).
- *What is a fluent page object?* Actions return the next page (`login()` returns `HomePage`), so the test reads as a user journey.
- *Should page objects contain assertions?* Usually no: they return values or pages, and tests decide what is right. Waiting for "page loaded" inside the page is fine.

**Advanced**
- *PageFactory or `By` locators?* PageFactory is concise but its proxies hide when lookups happen and do not support generics or lists of components well. Many teams use `By` fields with explicit waits instead. This repo keeps PageFactory because it teaches the classic style.
- *Page Component Model?* Split repeated parts (header, menu) into components used by several pages.

**Common mistakes:** static `WebElement` fields; locators inside tests; `Thread.sleep`; one page object doing everything.

## 2. TestNG

**Beginner**
- *Order of annotations?* `@BeforeSuite`, `@BeforeTest`, `@BeforeClass`, `@BeforeMethod`, `@Test`, then the `@After...` ones in reverse.
- *What is `testng.xml` for?* Choosing classes, groups, parameters, listeners and parallel settings without changing code.

**Intermediate**
- *Why `alwaysRun = true` on setup methods?* When you filter by group, configuration methods without the group do not run; `alwaysRun` keeps them (`TestBase`, `ExcelReaderTest`).
- *`priority` vs `dependsOnMethods`?* Both make tests depend on order. Prefer independent tests. `priority` only orders them; this repo keeps it on the two original login tests to show the order, and each test still runs on its own.
- *How do `@Parameters` and `@Optional` work?* A suite file passes values to a method; `@Optional` gives a default when none is set (`TestBase.setUp`).

**Advanced**
- *Why can't Surefire 3.7 read `testng.xml`?* Since 3.6, Surefire runs TestNG through the JUnit Platform (testng-engine) and no longer supports `suiteXmlFiles`. Tests are selected by class and group; suite files run with `exec:exec`.
- *`IRetryAnalyzer` vs `IAnnotationTransformer`?* The analyzer decides one retry; a transformer can attach it to every test. Global retry hides real failures, so this repo attaches it to live tests only.

## 3. Data-driven testing with Excel

**Beginner**
- *What does a `@DataProvider` return?* `Object[][]` or `Iterator<Object[]>`, one array per test run.
- *How does Apache POI read a cell?* Workbook, sheet, row, cell. `DataFormatter` returns the text Excel shows.

**Intermediate**
- *Why put data providers in their own class?* Several tests can share them with `dataProviderClass` (`LoginDataProviders`).
- *What went wrong in the old reader?* It compared cell type names as strings, built dates by string concatenation (March became "21"), always returned "" for booleans, and leaked streams on errors.

**Advanced**
- *Excel or JSON/CSV?* Excel is friendly for non-developers but binary (hard to review in git) and slow to read. JSON or CSV diff cleanly; databases or APIs suit large data. Never keep real credentials in any of them.
- *Can data-provider rows run in parallel?* Yes, `@DataProvider(parallel = true)` or `data-provider-thread-count`; any shared field in the test class then becomes a race.

## 4. Waits and synchronization

- *Implicit vs explicit wait?* Implicit applies to every `findElement`; explicit waits for a condition on one element. Mixing them makes timeouts add up unpredictably, so `DriverFactory` sets implicit to zero.
- *Why not `Thread.sleep`?* It always waits the full time and still fails when the page is slower.
- *Fluent wait?* An explicit wait with custom polling and ignored exceptions; `WebDriverWait` is one.
- **Scenario:** a test passes locally and fails in CI. Check headless window size, slower machines (timeouts), and missing explicit waits after clicks that load content.

## 5. Listeners, logging and reporting

- *Which TestNG listeners do you know?* `ITestListener`, `ISuiteListener`, `IReporter`, `IRetryAnalyzer`, `IAnnotationTransformer`, `IInvokedMethodListener`.
- *`IReporter` vs `ITestListener` for reports?* `IReporter` runs once at the end; `ITestListener` writes as tests run, so a crash still leaves a partial report and screenshots are taken at the failure.
- *What is `WebDriverListener`?* Selenium 4's event interface, registered with `EventFiringDecorator`. The old `WebDriverEventListener` and `EventFiringWebDriver` were removed.
- *What must never be logged?* Passwords, tokens and personal data. `WebEventListener` logs only how many characters were typed; the report masks data values.

## 6. Configuration and secrets

- *How do you run the same suite on dev and staging?* Externalized config overridden by environment (`Config`: `-D`, env var, file).
- *Where do credentials go?* CI secrets or a vault, read from environment variables. Never in code, properties files or Excel in git; rotate anything that was ever committed.
- *Why turn string settings into types?* So a typo fails in the first second with a clear message, not deep in Selenium after the Grid queued sessions. `Settings` checks every key and lists all problems at once.
- *How does one framework run locally and on a Grid?* A `driver.target` setting (`local` or `grid`) picks the driver; the tests do not change. Cloud providers are just another Grid URL plus credentials from secrets.
- **Scenario:** a run on the Grid hangs for minutes, then fails with a vague connection error. Validate `grid.url` at start-up (scheme, host) and say which target and URL a run uses in the log.

## 6b. Test data

- *Builder or factory?* A builder says how to build one object with defaults; a factory names the cases a test needs (`valid()`, `withMismatchedPasswords()`) and fills in fresh values.
- *Random data makes failures hard to repeat. What do you do?* Seed the generator, log the seed, and allow `-Ddata.seed=` to replay the same data.
- *Which e-mail addresses are safe in tests?* `example.com` (reserved for examples) with a unique part per test, so no mail reaches a person and runs do not collide.

## 7. Parallel, cross-browser and Grid

- *How do you make a framework parallel-safe?* No static driver: a `ThreadLocal<WebDriver>` (`DriverFactory`), no shared state in test fields, a report that keeps one entry per thread.
- *`parallel="methods"` vs `"classes"` vs `"tests"`?* Granularity of what runs at the same time. The cross-browser suite uses `tests`, one `<test>` per browser.
- *What is Selenium Grid 4 made of?* Router, distributor, session map, event bus and nodes; `selenium/hub` bundles the first ones. Nodes register over the event bus.
- **Scenario:** parallel runs fail randomly. Look for static fields, shared page objects, shared test data rows and too few Grid slots.

## 8. CI/CD

- *What does a good UI test pipeline do?* Builds on every PR, runs fast offline tests on each change, runs browsers in a matrix, publishes reports as artifacts, keeps flaky external checks from blocking merges.
- *Why `continue-on-error` for the live job?* A public demo being down is not a regression in this code.
- *Why does the live job fail when a test is skipped?* A skip means "not tested". Here the nopCommerce demo put a bot check in front of CI for months: both live tests skipped, the job was green, and nothing was tested. Counting skips made that visible; the fix was to move the flows to practice sites CI can reach.

## Frequently asked

- **Why Java 21 release but CI on 25?** 21 is the oldest LTS most companies run; building on 25 proves it works on the newest one.
- **Why AssertJ when TestNG has asserts?** TestNG 7.13 deprecates `org.testng.Assert`; AssertJ reads naturally and has soft assertions.
- **WebDriverManager?** Not needed since Selenium 4.6: Selenium Manager resolves drivers.

## Best practices and trade-offs

- Independent tests, explicit waits, one browser per test, data outside code, config outside code.
- More layers make a framework easier to change but harder for a beginner to follow; keep the layers this repo has and resist adding more until a second project needs them.
- Performance: browser start-up dominates; parallel runs and a Grid cut wall time, API logins cut per-test time.

## Official documentation

- Selenium: https://www.selenium.dev/documentation/
- TestNG: https://testng.org/
- ExtentReports: https://www.extentreports.com/docs/versions/5/java/index.html
- Apache POI: https://poi.apache.org/components/spreadsheet/
- AssertJ: https://assertj.github.io/doc/
- Maven Surefire and TestNG: https://maven.apache.org/surefire/maven-surefire-plugin/examples/testng.html
