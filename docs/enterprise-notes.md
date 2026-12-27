# Enterprise perspective

For each part of the framework: why companies use it, when not to, and what it costs.

## Page Object Model (`pages/`)
- **Why teams use it:** a locator changes in one place; tests read as business steps; new testers reuse pages.
- **When not to:** a one-off script or a spike; tiny suites where the extra classes cost more than they save.
- **Pros / cons:** maintainable and readable / more classes, and a badly split page object becomes a "god class".
- **Scalability:** split pages into components once the same header or table appears on many pages.
- **Security:** pages should never hold credentials; they receive them from the test.

## Base class and DriverFactory (`base/`, `driver/`)
- **Why:** one place decides how a browser starts (local, headless, Grid, cloud) and makes sure it closes.
- **When not to:** if a test runner extension or dependency injection container already manages drivers, a base class adds a second way.
- **Pros / cons:** simple, explicit lifecycle / inheritance ties every test to one parent; composition (a JUnit extension or TestNG listener that injects the driver) scales better across many teams.
- **Performance:** a browser per test method is the safest isolation and the slowest. Per class is faster but leaks state between tests.

## Configuration (`config/Config`)
- **Why:** one build runs on laptops, CI and Grids; secrets come from the environment.
- **When not to:** never skip it; even a learning repo needs no hard-coded paths.
- **Security:** keep only non-secret defaults in the file. Real credentials come from CI secrets or a vault. The demo login in this repo is public on the demo site.

## Excel data (`testdata/`, `dataproviders/`)
- **Why:** business testers can add rows without touching code.
- **When not to:** large or relational data (use a database or API), or when reviews matter (binary files do not diff; prefer CSV or JSON).
- **Maintainability:** keep one sheet per scenario type, with a header row; read by column name, never by index.
- **Security:** test data in git is public data. Use made-up values.

## Reporting and listeners (`reports/`, `utils/WebEventListener`)
- **Why:** a readable report with screenshots shortens triage for the whole team.
- **When not to:** if the company standard is Allure or a test management tool, use that instead of a second report.
- **Performance:** screenshots on failure only; base64 images make the HTML large in long suites.

## Retry (`listeners/RetryAnalyzer`)
- **Why:** external systems (public demos, third-party sandboxes) fail for reasons outside your code.
- **When not to:** never globally on your own application; it hides real bugs and flaky tests.
- **Trade-off:** fewer red builds versus hiding instability. Make retries visible (the Extent report marks them).

## Parallel, cross-browser and Grid (`testng-*.xml`, `docker-compose.yml`)
- **Why:** wall time drops roughly with the number of browsers you can run at once; browser coverage catches engine differences.
- **When not to:** when tests share data or accounts; fix isolation first.
- **Scalability:** Docker Grid for a team, Kubernetes (Selenium Grid Helm chart with autoscaling) or a cloud provider for many teams.
- **Security:** keep the Grid on a private network; it runs any browser session it is asked to.

## CI (`.github/workflows/ci.yml`)
- **Why:** every change proves the suite still runs; reports are attached to the run.
- **When not to:** never; but keep slow or external checks out of the merge gate.
- **Security:** read-only token permissions, pinned action major versions, Dependabot for actions and Maven.
