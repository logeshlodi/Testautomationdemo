package io.github.logeshlodi.hybrid.pages.controls;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.hybrid.pages.BasePage;

/**
 * File download (www.selenium.dev/selenium/web/downloads/download.html).
 *
 * <p>The browser saves the file, not Selenium, so a test checks the download folder: wait until the
 * file is there and complete (Chrome writes {@code .crdownload} first), then read it.
 * The folder is set before the click (see {@code BrowserFeatures.downloadTo}).
 * Dec 2026: added for the controls examples.
 */
public class FileDownloadPage extends BasePage {

    public FileDownloadPage(WebDriver driver) {
        super(driver);
    }

    public FileDownloadPage open(String url) {
        driver.get(url);
        wait.until(ExpectedConditions.elementToBeClickable(By.id("file-1")));
        return this;
    }

    /** The file name in the first link's address: "file_1.txt". */
    public String firstFileName() {
        String href = driver.findElement(By.id("file-1")).getDomProperty("href");
        return href.substring(href.lastIndexOf('/') + 1);
    }

    /** Clicks the first link and waits up to 30 s for the finished file in the folder. */
    public Path downloadFirstFile(Path folder) {
        String name = firstFileName();
        click(driver.findElement(By.id("file-1")));
        Path file = folder.resolve(name);
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(d -> Files.isRegularFile(file) && sizeOf(file) > 0
                && !Files.exists(folder.resolve(name + ".crdownload")));
        return file;
    }

    private static long sizeOf(Path file) {
        try {
            return Files.size(file);
        } catch (IOException e) {
            return 0; // not there yet, or being renamed from .crdownload: the wait looks again
        }
    }
}
