package io.github.logeshlodi.hybrid.base;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

import io.github.logeshlodi.hybrid.driver.DriverFactory;
import io.github.logeshlodi.hybrid.reports.ExtentReportListener;

/**
 * Parent of every browser test: a fresh browser before each test method, closed after it.
 *
 * <p>What changed and why (the old class was {@code Testbase}):
 * <ul>
 *   <li>It held {@code public static WebDriver driver} and {@code public static Properties prop},
 *       and page objects extended it to reach them. Global state like that breaks parallel runs
 *       and hides what a class depends on. Now the driver lives in {@link DriverFactory}
 *       and page objects receive it in their constructor (dependency injection).</li>
 *   <li>Its constructor loaded the config from a D:\ path; now {@code io.github.logeshlodi.hybrid.config.Config} does.</li>
 *   <li>{@code initialization()} became {@link #setUp()}, run by TestNG, so a test cannot forget it.</li>
 *   <li>{@code alwaysRun = true} keeps setup and teardown running when tests are filtered by group.</li>
 *   <li>The Extent listener is attached here, so every test class gets a report entry for free.</li>
 * </ul>
 */
@Listeners(ExtentReportListener.class)
public abstract class TestBase {

    /**
     * {@code browser} comes from a suite file's {@code <parameter name="browser" value="firefox"/>}.
     * {@link Optional} makes it empty when no suite file sets it, and then Config decides.
     */
    @BeforeMethod(alwaysRun = true)
    @Parameters("browser")
    public void setUp(@Optional("") String browser) {
        DriverFactory.start(browser);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverFactory.quit();
    }

    /** The browser of the test running on this thread. */
    protected WebDriver driver() {
        return DriverFactory.getDriver();
    }
}
