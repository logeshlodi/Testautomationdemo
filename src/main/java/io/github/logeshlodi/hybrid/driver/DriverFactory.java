package io.github.logeshlodi.hybrid.driver;

import java.net.MalformedURLException;
import java.net.URI;
import java.time.Duration;
import java.util.Locale;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.safari.SafariDriver;
import org.openqa.selenium.safari.SafariOptions;
import org.openqa.selenium.support.events.EventFiringDecorator;

import io.github.logeshlodi.hybrid.config.Config;
import io.github.logeshlodi.hybrid.config.Settings;
import io.github.logeshlodi.hybrid.utils.WebEventListener;

/**
 * Creates and holds one WebDriver per thread (Factory pattern + ThreadLocal).
 *
 * <p>What changed and why:
 * <ul>
 *   <li>The old base class kept {@code public static WebDriver driver}. Two tests running at
 *       the same time would share one browser. A ThreadLocal gives each thread its own.</li>
 *   <li>The browser comes from {@code browser} in Config. The old code read "browsername" and then
 *       always started Chrome anyway.</li>
 *   <li>No {@code System.setProperty("webdriver.chrome.driver", "D:\\...")} and no WebDriverManager:
 *       since Selenium 4.6, Selenium Manager finds or downloads the right driver by itself.</li>
 *   <li>The browser is wrapped with {@link EventFiringDecorator} so {@link WebEventListener}
 *       really receives events. Before, the listener class existed but was never registered.</li>
 *   <li>{@code grid.url} runs the same tests on a Selenium Grid or a cloud provider.</li>
 *   <li>Dec 2026: settings come typed and checked from {@link Settings}, so a typo in the browser,
 *       a timeout or the Grid address stops the run with a clear message before a browser starts,
 *       and {@code driver.target=local|grid} says where the browser runs.</li>
 * </ul>
 */
public final class DriverFactory {

    private static final Logger LOG = LogManager.getLogger(DriverFactory.class);
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();
    private static final ThreadLocal<String> BROWSER = new ThreadLocal<>();

    private DriverFactory() {
    }

    /** Starts a browser for the current thread, using browser, headless and target from Settings. */
    public static WebDriver start() {
        return start("");
    }

    /**
     * Starts the given browser for the current thread. An empty name means "use Settings".
     * A TestNG suite file passes the name with a {@code <parameter name="browser">}, which is how
     * one suite runs the same tests in Chrome, Firefox and Edge (see suites/cross-browser.xml).
     */
    public static WebDriver start(String browserName) {
        Settings settings = Settings.current();
        String browser = browserName == null || browserName.isBlank()
                ? settings.browser().id()
                : Settings.Browser.parse(browserName).id();
        BROWSER.set(browser);
        boolean headless = settings.headless();
        String where = settings.gridUrl().map(uri -> " on " + uri).orElse("");

        Capabilities options = options(browser, headless);
        WebDriver raw = switch (settings.target()) {
            case LOCAL -> local(browser, options);
            case GRID -> remote(settings.gridUrl().orElseThrow(), options);
        };
        WebDriver driver = new EventFiringDecorator<>(new WebEventListener()).decorate(raw);

        try {
            // Explicit waits (WebDriverWait in BasePage) do the waiting. Mixing them with an implicit
            // wait makes timeouts add up in surprising ways, so the implicit wait stays at zero.
            driver.manage().timeouts().implicitlyWait(Duration.ZERO);
            driver.manage().timeouts().pageLoadTimeout(settings.pageLoad());
            // No deleteAllCookies(): the old code called it, but every test now gets a brand-new browser
            // profile with no cookies, and on a fresh Edge session the call itself could time out.
            if (!headless) {
                driver.manage().window().maximize();
            }
        } catch (RuntimeException e) {
            // Setup failed after the browser started: close it, or it would stay open for the whole run.
            raw.quit();
            throw e;
        }
        LOG.info("Started {}{}{}", browser, headless ? " (headless)" : "", where);
        DRIVER.set(driver);
        return driver;
    }

    /** The current thread's browser. Fails loudly when no browser was started. */
    public static WebDriver getDriver() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException("No browser is running on this thread. Call DriverFactory.start() first.");
        }
        return driver;
    }

    /** True when the current thread has a browser (used by listeners, which may run without one). */
    public static boolean hasDriver() {
        return DRIVER.get() != null;
    }

    public static void quit() {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                DRIVER.remove();
                BROWSER.remove();
            }
        }
    }

    /** The browser of the current thread's test, or the configured one when none is running. */
    public static String browserName() {
        String current = BROWSER.get();
        return current != null ? current : Config.get("browser", "chrome").toLowerCase(Locale.ROOT);
    }

    private static Capabilities options(String browser, boolean headless) {
        Capabilities options = baseOptions(browser, headless);
        String extra = Config.get("browser.args");
        if (!extra.isEmpty()) {
            // browser.args (or BROWSER_ARGS) adds command-line arguments without a code change,
            // for example to turn on the browser's own log while chasing a CI failure.
            String[] args = extra.split("\\s+");
            switch (options) {
                case ChromeOptions o -> o.addArguments(args);
                case EdgeOptions o -> o.addArguments(args);
                case FirefoxOptions o -> o.addArguments(args);
                default -> LOG.warn("browser.args is not supported for {}; ignored", browser);
            }
        }
        return options;
    }

    private static Capabilities baseOptions(String browser, boolean headless) {
        return switch (browser) {
            case "chrome" -> {
                ChromeOptions o = new ChromeOptions();
                if (headless) {
                    o.addArguments("--headless=new", "--window-size=1920,1080");
                }
                yield o;
            }
            case "firefox" -> {
                FirefoxOptions o = new FirefoxOptions();
                if (headless) {
                    o.addArguments("-headless", "-width=1920", "-height=1080");
                }
                yield o;
            }
            case "edge" -> {
                EdgeOptions o = new EdgeOptions();
                if (headless) {
                    o.addArguments("--headless=new", "--window-size=1920,1080");
                }
                // Every session gets a brand-new Edge profile, so without these flags Edge runs its
                // first-run setup (welcome page, default-browser check, offer to import another
                // browser's data) on every start; a test has no use for it. /dev/shm is small on CI
                // machines and in containers, so Edge writes shared memory to /tmp instead.
                // (The slow first Edge start on a fresh Linux CI machine is handled in ci.yml.)
                o.addArguments("--no-first-run", "--no-default-browser-check", "--disable-dev-shm-usage");
                yield o;
            }
            case "safari" -> new SafariOptions();
            default -> throw new IllegalArgumentException(
                    "Unknown browser '" + browser + "'. Use chrome, firefox, edge or safari.");
        };
    }

    private static WebDriver local(String browser, Capabilities options) {
        return switch (browser) {
            case "chrome" -> new ChromeDriver((ChromeOptions) options);
            case "firefox" -> new FirefoxDriver((FirefoxOptions) options);
            case "edge" -> new EdgeDriver((EdgeOptions) options);
            case "safari" -> new SafariDriver((SafariOptions) options);
            default -> throw new IllegalArgumentException(browser);
        };
    }

    private static WebDriver remote(URI gridUrl, Capabilities options) {
        try {
            return new RemoteWebDriver(gridUrl.toURL(), options);
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("grid.url is not a valid URL: " + gridUrl, e);
        }
    }
}
