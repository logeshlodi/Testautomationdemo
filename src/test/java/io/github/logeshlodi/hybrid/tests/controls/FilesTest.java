package io.github.logeshlodi.hybrid.tests.controls;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.testng.SkipException;
import org.testng.annotations.Test;

import io.github.logeshlodi.hybrid.base.TestBase;
import io.github.logeshlodi.hybrid.listeners.RetryAnalyzer;
import io.github.logeshlodi.hybrid.pages.controls.FileDownloadPage;
import io.github.logeshlodi.hybrid.pages.controls.FileUploadPage;
import io.github.logeshlodi.hybrid.practice.ControlUrls;
import io.github.logeshlodi.hybrid.utils.BrowserFeatures;

/** File upload (the-internet) and file download with a check of the saved file (selenium.dev). */
public class FilesTest extends TestBase {

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class, description = "Upload a file")
    public void upload() throws IOException {
        Path file = Files.createTempFile("hybrid-upload-", ".txt");
        Files.writeString(file, "Uploaded by the hybrid framework's controls examples.");
        FileUploadPage page = new FileUploadPage(driver()).open(ControlUrls.theInternet("upload"));

        assertThat(page.upload(file)).isEqualTo(file.getFileName().toString());
        assertThat(page.heading()).isEqualTo("File Uploaded!");
    }

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class, description = "Download a file and check it")
    public void download() throws IOException {
        Path folder = Files.createDirectories(Path.of("target", "downloads", "download-" + System.nanoTime()));
        if (!BrowserFeatures.downloadTo(driver(), folder)) {
            throw new SkipException("Setting the download folder needs Chrome or Edge (CDP); this browser has none");
        }
        FileDownloadPage page = new FileDownloadPage(driver()).open(ControlUrls.seleniumWeb("downloads/download.html"));

        Path file = page.downloadFirstFile(folder);

        assertThat(file.getFileName().toString()).isEqualTo("file_1.txt");
        assertThat(Files.readString(file)).isNotBlank();
    }
}
