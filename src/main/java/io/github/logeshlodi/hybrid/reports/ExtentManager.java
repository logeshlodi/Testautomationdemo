package io.github.logeshlodi.hybrid.reports;

import java.nio.file.Path;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import io.github.logeshlodi.hybrid.config.Config;
import io.github.logeshlodi.hybrid.driver.DriverFactory;

/**
 * Holds the one ExtentReports instance for the whole run.
 *
 * <p>Why a lazy holder: the report must be created once and shared by all threads. The
 * "initialization-on-demand holder" idiom gives a thread-safe singleton without locks.
 * The report goes to target/extent-reports (change it with -Dextent.report.path=...),
 * inside target/ so a report is never committed again.
 */
public final class ExtentManager {

    private ExtentManager() {
    }

    private static final class Holder {
        private static final ExtentReports INSTANCE = create();
    }

    public static ExtentReports get() {
        return Holder.INSTANCE;
    }

    public static Path reportPath() {
        return Path.of(Config.get("extent.report.path", "target/extent-reports/extent-report.html"));
    }

    private static ExtentReports create() {
        ExtentSparkReporter spark = new ExtentSparkReporter(reportPath().toFile());
        spark.config().setDocumentTitle("Testautomationdemo");
        spark.config().setReportName("Hybrid framework: POM + TestNG + Excel data");
        spark.config().setTheme(Theme.STANDARD);
        spark.config().setTimeStampFormat("yyyy-MM-dd HH:mm:ss");

        ExtentReports extent = new ExtentReports();
        extent.attachReporter(spark);
        extent.setSystemInfo("OS", System.getProperty("os.name"));
        extent.setSystemInfo("Java", System.getProperty("java.version"));
        extent.setSystemInfo("Browser", DriverFactory.browserName());
        String grid = Config.get("grid.url");
        extent.setSystemInfo("Runs on", grid.isEmpty() ? "local browser" : "Selenium Grid " + grid);
        return extent;
    }
}
