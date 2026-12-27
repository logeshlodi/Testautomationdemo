# Laptop files (December 2026)

The uncommitted work from an old laptop clone was pushed to the `laptop-files` branch as one
commit (`7200a93`, 43 files, old `Testautomationdemo/` subfolder layout). This page records what
was in it and where each part went, so nothing is lost.

## More ways: two ways to build the Extent report

| | Default way | Second way (from the laptop) |
|---|---|---|
| Class | `reports/ExtentReportListener` + `reports/ExtentManager` | `reports/ExtentReporterNG` |
| TestNG hook | `ITestListener`: one entry per test as it runs | `IReporter`: whole report once, after the run |
| Screenshots on failure | Yes | No, the browser is already closed |
| Parallel runs | Safe (ThreadLocal) | Safe (runs once, at the end) |
| If the JVM dies mid-run | Report has the tests so far | No report |
| Report | `target/extent-reports/extent-report.html` | `target/extent-reports/extent-reporterng.html` |

The laptop version had already moved `ExtentReporterNG` from ExtentReports 2 to ExtentReports 5.
It is kept with the same structure; the report path now comes from `extent.reporterng.path` in
`config.properties`. `ExtentReporterNGTest` checks it offline. Run both side by side:

```bash
./mvnw test-compile exec:exec -Dsuite=suites/regression.xml
```

## What was in the commit

| Laptop file | Where it went |
|-------------|---------------|
| `src/main/java/com/qa/ExtendsRep/ExtentReporterNG.java` (ExtentReports 2 -> 5) | `src/main/java/io/github/logeshlodi/hybrid/reports/ExtentReporterNG.java`, kept as the second way above |
| `src/main/java/com/qa/testdata/ExelReader.java` (`HSSFDateUtil` -> `DateUtil`) | Already covered: `testdata/ExcelReader` reads cells with `DataFormatter`, so no date utility is needed |
| `src/bin/com/qa/config/config.properties` (OrangeHRM trial -> nopCommerce demo) | Already covered: `src/main/resources/config.properties` has the same public nopCommerce demo login |
| `src/bin/com/qa/testdata/ExcelUtil.xlsx` | Not committed: it holds a login that is not a public demo value. The practice data is `src/test/resources/testdata/login-data.xlsx` |
| `pom.xml` | Compared with the modernized pom: nothing was missing (see below) |
| `.gitignore`, `src/bin/.gitignore` | Already covered by the root `.gitignore` (`/target/`, `bin/`) |
| `src/bin/**/*.class` (10), `target/**` (13, 3 of them deleted on the laptop) | Not committed: compiled output |
| `test-output/` (9) | Not committed: TestNG run output |
| `.classpath`, `.project`, `.settings/*` (4) | Not committed: Eclipse settings, re-created from `pom.xml` |

`src/bin` was where Eclipse used to put compiled classes and a copy of the resources; config and
test data now live in `src/main/resources` and `src/test/resources`.

## The laptop pom next to the modernized pom

| Laptop pom | Modernized pom |
|------------|----------------|
| `maven.compiler.release` 25 | 21; CI also builds and runs on Java 25 |
| Selenium 4.26.0, TestNG 7.10.2, POI 5.3.0, ExtentReports 5.1.1, Log4j 2.24.3 | Selenium 4.55.0, TestNG 7.13.0, POI 6.0.1, ExtentReports 5.1.2, Log4j 2.26.1 |
| WebDriverManager 5.9.3 | Not used: Selenium Manager in Selenium 4.6+ downloads the driver |
| commons-io 2.17.0 | Not used by any class |
| Surefire 3.2.5 with `testng.xml` | Surefire 3.7.0 by group, `suites/regression.xml` runs with `exec:exec` |
