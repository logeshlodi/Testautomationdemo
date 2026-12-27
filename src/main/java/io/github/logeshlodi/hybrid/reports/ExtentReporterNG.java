package io.github.logeshlodi.hybrid.reports;

import java.nio.file.Path;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.testng.IReporter;
import org.testng.IResultMap;
import org.testng.ISuite;
import org.testng.ISuiteResult;
import org.testng.ITestContext;
import org.testng.ITestResult;
import org.testng.xml.XmlSuite;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import io.github.logeshlodi.hybrid.config.Config;

/**
 * Second way to build the Extent report: once, at the end of the run, from TestNG's results
 * ({@link IReporter}).
 *
 * <p>This is the laptop version of the original {@code ExtentReporterNG}, moved from
 * ExtentReports 2 ({@code com.relevantcodes}) to ExtentReports 5 ({@link ExtentSparkReporter},
 * {@code createTest}, {@link Status}). Compare it with {@link ExtentReportListener}, the way the
 * framework uses by default:
 * <ul>
 *   <li>{@code ExtentReporterNG} (here) sees the finished results only: simple, one class, no
 *       ThreadLocal, but no screenshots (the browser is closed by then) and no report if the
 *       JVM dies mid-run.</li>
 *   <li>{@code ExtentReportListener} writes each test as it runs, with a screenshot on failure,
 *       and is safe for parallel runs.</li>
 * </ul>
 *
 * <p>Modernized from the laptop version: the report goes to {@code extent.reporterng.path}
 * (default {@code target/extent-reports/extent-reporterng.html}) instead of TestNG's output folder.
 * It is attached in {@code suites/regression.xml}, so the classic suite run
 * ({@code ./mvnw test-compile exec:exec -Dsuite=suites/regression.xml}) writes both reports side by side.
 */
public class ExtentReporterNG implements IReporter {

    private final Path reportPath;
    private ExtentReports extent;

    /** Used when TestNG creates the listener from {@code suites/regression.xml}. */
    public ExtentReporterNG() {
        this(Path.of(Config.get("extent.reporterng.path", "target/extent-reports/extent-reporterng.html")));
    }

    public ExtentReporterNG(Path reportPath) {
        this.reportPath = reportPath;
    }

    @Override
    public void generateReport(List<XmlSuite> xmlSuites, List<ISuite> suites, String outputDirectory) {
        ExtentSparkReporter htmlReporter = new ExtentSparkReporter(reportPath.toFile());
        htmlReporter.config().setReportName("Built at the end of the run (IReporter)");
        extent = new ExtentReports();
        extent.attachReporter(htmlReporter);

        for (ISuite suite : suites) {
            Map<String, ISuiteResult> result = suite.getResults();

            for (ISuiteResult r : result.values()) {
                ITestContext context = r.getTestContext();

                buildTestNodes(context.getPassedTests(), Status.PASS);
                buildTestNodes(context.getFailedTests(), Status.FAIL);
                buildTestNodes(context.getSkippedTests(), Status.SKIP);
            }
        }

        extent.flush(); // Write everything to the report
    }

    private void buildTestNodes(IResultMap tests, Status status) {
        for (ITestResult result : tests.getAllResults()) {
            ExtentTest test = extent.createTest(result.getMethod().getMethodName());

            test.getModel().setStartTime(getTime(result.getStartMillis()));
            test.getModel().setEndTime(getTime(result.getEndMillis()));

            // Assign groups as categories
            for (String group : result.getMethod().getGroups()) {
                test.assignCategory(group);
            }

            if (result.getThrowable() != null) {
                test.log(status, result.getThrowable());
            } else {
                test.log(status, "Test " + status.toString().toLowerCase() + "ed");
            }
        }
    }

    private static Date getTime(long millis) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(millis);
        return calendar.getTime();
    }

    /** Where this reporter writes its HTML. */
    public Path reportPath() {
        return reportPath;
    }
}
