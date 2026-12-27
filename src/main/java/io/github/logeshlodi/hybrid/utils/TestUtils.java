package io.github.logeshlodi.hybrid.utils;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

/**
 * Small helpers that do not belong to one page.
 *
 * <p>What changed and why:
 * <ul>
 *   <li>The PAGE_LOAD_TIMEOUT and IMPLICIT_WAIT constants moved to config.properties
 *       ({@code page.load.timeout.seconds}, {@code explicit.wait.seconds}), so they can change
 *       per environment without a rebuild.</li>
 *   <li>It no longer extends the base class to reach a static driver; the driver is a parameter.</li>
 *   <li>Commons IO's FileUtils.copyFile became {@link Files#copy}: one dependency less.</li>
 *   <li>Screenshots go to target/screenshots, so they are cleaned by {@code mvn clean}
 *       and never committed.</li>
 * </ul>
 */
public final class TestUtils {

    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS");

    private TestUtils() {
    }

    /** Saves a PNG of the current page and returns where it went. */
    public static Path takeScreenshot(WebDriver driver, String name) {
        Path target = Path.of("target", "screenshots", safe(name) + "-" + LocalDateTime.now().format(STAMP) + ".png");
        try {
            Files.createDirectories(target.getParent());
            Path source = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE).toPath();
            return Files.copy(source, target);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save screenshot " + target, e);
        }
    }

    /** Keeps letters, digits, dot, dash and underscore, so any test name is a valid file name. */
    static String safe(String name) {
        return name.replaceAll("[^A-Za-z0-9._-]", "_");
    }
}
