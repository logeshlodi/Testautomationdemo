# Execution guide

## 1. Install

1. Install a JDK 21 or newer (Temurin from adoptium.net, or your package manager). Check: `java -version`.
2. Install Chrome, Firefox or Edge. Selenium Manager downloads the matching driver on the first run.
3. Optional: Docker Desktop (or Docker Engine on Linux) for Selenium Grid.
4. Clone the repo and open a terminal in the `project-selenium-testng-hybrid` folder.

No Maven install is needed: `./mvnw` (macOS/Linux) and `mvnw.cmd` (Windows) download Maven 3.10.3 the first time.

## 2. Build and run

```bash
./mvnw verify -Plive               # every browser test on the live practice sites
./mvnw verify                      # framework tests + browser tests on the local copies
./mvnw verify -Dheadless=true      # same, no browser window
./mvnw verify -Pno-browser         # only the framework tests (no browser needed)
./mvnw verify -Dbrowser=edge       # another browser
./mvnw verify -Dgroups=smoke       # one group
./mvnw verify -Pparallel           # three tests at a time
./mvnw test -Dtest=SignupPageTest  # one class
```

Suite files (classic TestNG runner, separate Java process, so settings go in environment variables):

```bash
./mvnw test-compile exec:exec -Dsuite=suites/regression.xml
HEADLESS=true ./mvnw test-compile exec:exec -Dsuite=suites/parallel.xml
./mvnw test-compile exec:exec -Dsuite=suites/extent-reporterng.xml   # the old reports suite: ExtentReporterNG, one test at a time
```

On Windows PowerShell: `$env:HEADLESS="true"; .\mvnw.cmd test-compile exec:exec "-Dsuite=suites/regression.xml"`.

## 3. Reports

| File | Content |
|---|---|
| `target/extent-reports/extent-report.html` | Extent report, screenshots on failure |
| `target/surefire-reports/` | JUnit-style XML and text results for CI |
| `target/testng-output/` | TestNG's own reports for suite-file runs |
| `target/logs/test-automation.log` | Log4j log |
| `target/screenshots/` | PNGs from `TestUtils.takeScreenshot` |

## 4. Selenium Grid with Docker

```bash
docker compose up -d                                   # hub + Chrome, Firefox, Edge nodes
./mvnw verify -Dgrid.url=http://localhost:4444 -Dbrowser=firefox
GRID_URL=http://localhost:4444 ./mvnw test-compile exec:exec -Dsuite=suites/cross-browser.xml
docker compose down
```

The Grid UI is at http://localhost:4444/ui. The compose file uses host networking so the browsers in the containers can open the practice site on 127.0.0.1. That needs Linux, or Docker Desktop 4.34+ with host networking turned on.

## 5. IDE

- **IntelliJ IDEA:** open the `project-selenium-testng-hybrid` folder. Right-click a test class, a method or a `testng*.xml` file and choose Run. Set VM options such as `-Dbrowser=firefox` in the run configuration.
- **Eclipse:** Import > Existing Maven Projects; install "TestNG for Eclipse" from the Marketplace.
- **VS Code:** install the recommended extensions (Java Extension Pack, TestNG runner); the Testing view lists the tests.

## 6. CI

`.github/workflows/ci.yml` runs on every push to `main`, every pull request, weekly on Mondays and on demand:

- **test:** Ubuntu and Windows, Java 21 and 25, Chrome, Firefox and Edge, headless; plus the suite file on one job.
- **parallel:** `-Pparallel`, the parallel and smoke suite files.
- **grid:** Selenium Grid in Docker Compose, all tests in Firefox, then the cross-browser suite.
- **live:** every browser test on the live practice sites (OrangeHRM demo, Tricentis Demo Web Shop) with `-Plive`; allowed to fail, but it fails on a skipped test and lists every test in the job summary.

Reports are uploaded as artifacts on each job.

## 7. Troubleshooting

| Problem | Cause and fix |
|---|---|
| `SessionNotCreatedException`, driver download fails | Selenium Manager cannot reach the internet. Behind a proxy set `HTTPS_PROXY`, or install the driver and put it on `PATH`. |
| Tests time out only in CI | Headless window is small or the runner is slow. Headless runs use 1920x1080; raise `explicit.wait.seconds` if needed. |
| A live test is skipped | `LiveLoginPageTest` skips when the site shows a "verify you are human" page to the automated browser (that is the site's choice, not a bug). The CI live job fails on a skip, so it is not mistaken for a pass. If it keeps happening, move the flow to another practice site, as was done in Dec 2026 when the nopCommerce demo started doing it. |
| `aCompleteFormRegisters` fails live with "The specified email already exists" | Each run makes a new address; if you changed the test to a fixed address, change it back. |
| `No tests were executed` with `-Dtest=...` | Check the class name; with group filtering add `-Dgroups=local` or remove the filter. |
| Grid tests cannot open `127.0.0.1` | The nodes are not on host networking. Use the compose file as is, on Linux or with Docker Desktop host networking. |
| Edge fails to start on Linux | See the "Let Edge start" step in the CI file (sandbox permissions). |
| `Unsafe::objectFieldOffset` warning on Java 25 | Comes from Byte Buddy inside AssertJ's soft assertions; harmless. |
