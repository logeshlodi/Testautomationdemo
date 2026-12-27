package io.github.logeshlodi.hybrid.reports;

import java.util.Arrays;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import io.github.logeshlodi.hybrid.driver.DriverFactory;

/**
 * Writes every test into the Extent HTML report while the tests run.
 *
 * <p>What changed and why (the old class was {@code ExtentReporterNG}):
 * <ul>
 *   <li>It used ExtentReports 2.x (com.relevantcodes), which has had no release since 2017,
 *       and built the report only at the very end from TestNG's results ({@code IReporter}).
 *       This is ExtentReports 5 and an {@link ITestListener}: one entry per test as it runs,
 *       with the failure, a screenshot, the browser and the TestNG groups.</li>
 *   <li>Data-driven rows show their values in the name, so each row can be told apart.</li>
 *   <li>Each thread keeps its own current test in a ThreadLocal, ready for parallel runs.</li>
 * </ul>
 *
 * <p>Maven runs TestNG through the JUnit Platform, which first does "dry runs" to discover the
 * tests. TestNG still calls listeners then, so every method returns early in a dry run.
 */
public class ExtentReportListener implements ITestListener {

    private static final ThreadLocal<ExtentTest> CURRENT = new ThreadLocal<>();

    private static boolean isDryRun() {
        return Boolean.getBoolean("testng.mode.dryrun");
    }

    @Override
    public void onTestStart(ITestResult result) {
        if (isDryRun()) {
            return;
        }
        String name = result.getMethod().getMethodName();
        if (result.getParameters().length > 0) {
            name += " " + Arrays.toString(masked(result.getParameters()));
        }
        String description = result.getMethod().getDescription();
        ExtentTest test = ExtentManager.get().createTest(name, description == null ? "" : description);
        test.assignCategory(result.getTestClass().getRealClass().getSimpleName());
        Arrays.stream(result.getMethod().getGroups()).forEach(test::assignCategory);
        test.assignDevice(DriverFactory.browserName());
        CURRENT.set(test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        if (isDryRun()) {
            return;
        }
        current(result).pass("Test passed");
        CURRENT.remove();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        if (isDryRun()) {
            return;
        }
        logWithScreenshot(current(result), Status.FAIL, result.getThrowable());
        CURRENT.remove();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        if (isDryRun()) {
            return;
        }
        ExtentTest test = current(result);
        if (result.wasRetried()) {
            // TestNG reports the failed attempt of a retried test as skipped; show why it was retried.
            test.assignCategory("retried");
            logWithScreenshot(test, Status.SKIP, result.getThrowable());
        } else {
            test.skip(result.getThrowable() == null ? new Throwable("Skipped") : result.getThrowable());
        }
        CURRENT.remove();
    }

    @Override
    public void onFinish(ITestContext context) {
        if (!isDryRun()) {
            // Writes the HTML. Safe to call more than once; each call rewrites the file.
            ExtentManager.get().flush();
        }
    }

    /** A test skipped before onTestStart (for example a failed setup) still gets an entry. */
    private static ExtentTest current(ITestResult result) {
        ExtentTest test = CURRENT.get();
        return test != null ? test : ExtentManager.get().createTest(result.getName());
    }

    /** Data rows may hold passwords: only the first value (the user name) is shown in the report. */
    private static Object[] masked(Object[] parameters) {
        Object[] copy = parameters.clone();
        for (int i = 1; i < copy.length; i++) {
            copy[i] = "***";
        }
        return copy;
    }

    private static void logWithScreenshot(ExtentTest test, Status status, Throwable error) {
        Throwable cause = error == null ? new Throwable(status.toString()) : error;
        if (DriverFactory.hasDriver()) {
            WebDriver driver = DriverFactory.getDriver();
            try {
                String base64 = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
                test.log(status, cause, MediaEntityBuilder.createScreenCaptureFromBase64String(base64).build());
                return;
            } catch (RuntimeException e) {
                test.warning("No screenshot: " + e.getMessage());
            }
        }
        test.log(status, cause);
    }
}
