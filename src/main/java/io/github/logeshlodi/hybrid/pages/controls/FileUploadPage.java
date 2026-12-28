package io.github.logeshlodi.hybrid.pages.controls;

import java.nio.file.Path;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import io.github.logeshlodi.hybrid.pages.BasePage;

/**
 * File upload (the-internet.herokuapp.com/upload).
 *
 * <p>Never click the "Choose file" button: that opens the operating system's dialog, which
 * Selenium cannot reach. Type the file's absolute path into the {@code <input type="file">}
 * instead. On a Grid, Selenium copies the file to the remote browser when a
 * {@code LocalFileDetector} is set. Dec 2026: added for the controls examples.
 */
public class FileUploadPage extends BasePage {

    public FileUploadPage(WebDriver driver) {
        super(driver);
    }

    public FileUploadPage open(String url) {
        driver.get(url);
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("file-upload")));
        return this;
    }

    /** Chooses the file, presses Upload and returns the file name the site shows. */
    public String upload(Path file) {
        driver.findElement(By.id("file-upload")).sendKeys(file.toAbsolutePath().toString());
        click(driver.findElement(By.id("file-submit")));
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("uploaded-files"))).getText().trim();
    }

    public String heading() {
        return driver.findElement(By.tagName("h3")).getText().trim();
    }
}
