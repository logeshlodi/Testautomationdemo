package io.github.logeshlodi.hybrid.tests.controls;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.testng.SkipException;
import org.testng.annotations.Test;

import io.github.logeshlodi.hybrid.base.TestBase;
import io.github.logeshlodi.hybrid.dataproviders.ControlDataProviders;
import io.github.logeshlodi.hybrid.listeners.RetryAnalyzer;
import io.github.logeshlodi.hybrid.pages.controls.GeolocationPage;
import io.github.logeshlodi.hybrid.pages.controls.LinksAndImagesPage;
import io.github.logeshlodi.hybrid.pages.controls.SecureAreaLoginPage;
import io.github.logeshlodi.hybrid.practice.ControlUrls;
import io.github.logeshlodi.hybrid.utils.BrowserFeatures;
import io.github.logeshlodi.hybrid.utils.TestUtils;

/**
 * What the browser does around the page: logins (form and HTTP basic auth), cookies, local
 * storage, screenshots, links and broken images, and the location and notification permissions
 * (the-internet). Location and notifications need Chrome or Edge; other browsers skip them.
 */
public class BrowserFeaturesTest extends TestBase {

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class,
            dataProvider = "secureLogins", dataProviderClass = ControlDataProviders.class,
            description = "A login form, right and wrong logins from Excel")
    public void loginForm(String user, String password, String expectedMessage) {
        SecureAreaLoginPage page = new SecureAreaLoginPage(driver()).open(ControlUrls.theInternet("login"));

        assertThat(page.logIn(user, password)).isEqualTo(expectedMessage);
    }

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class, description = "HTTP basic authentication")
    public void basicAuth() {
        // The-internet's home page prints this practice login for its Basic Auth page: admin / admin.
        String url = ControlUrls.withLogin(ControlUrls.theInternet("basic_auth"), "admin", "admin");

        String text = new SecureAreaLoginPage(driver()).open(url).paragraph();

        assertThat(text).startsWith("Congratulations! You must have the proper credentials.");
    }

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class, description = "Add, read and delete a cookie")
    public void cookies() {
        driver().get(ControlUrls.theInternet(""));
        driver().manage().addCookie(new Cookie("lesson", "cookies"));

        assertThat(driver().manage().getCookieNamed("lesson").getValue()).isEqualTo("cookies");
        driver().manage().deleteCookieNamed("lesson");
        assertThat(driver().manage().getCookieNamed("lesson")).isNull();
    }

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class, description = "Local storage is kept after a reload")
    public void localStorage() {
        driver().get(ControlUrls.theInternet(""));
        BrowserFeatures.setLocalStorage(driver(), "lesson", "storage");

        driver().navigate().refresh();

        assertThat(BrowserFeatures.localStorage(driver(), "lesson")).isEqualTo("storage");
    }

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class, description = "Screenshot of the page and of one element")
    public void screenshots() throws IOException {
        driver().get(ControlUrls.theInternet(""));

        Path page = TestUtils.takeScreenshot(driver(), "controls-page");
        Path element = Files.createDirectories(Path.of("target", "screenshots")).resolve("controls-heading.png");
        Files.copy(driver().findElement(By.tagName("h1")).getScreenshotAs(OutputType.FILE).toPath(), element,
                java.nio.file.StandardCopyOption.REPLACE_EXISTING);

        assertThat(Files.size(page)).isPositive();
        assertThat(Files.size(element)).isPositive().isLessThan(Files.size(page));
    }

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class, description = "Links: follow one, find the broken ones")
    public void links() {
        LinksAndImagesPage page = new LinksAndImagesPage(driver()).open(ControlUrls.theInternet("status_codes"));

        Map<String, Integer> statuses = page.contentLinkStatuses();

        assertThat(statuses).containsEntry("200", 200).containsEntry("301", 301).containsEntry("404", 404).containsEntry("500", 500);
        assertThat(page.followLink("404")).endsWith("/status_codes/404");
    }

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class, description = "Find the broken images")
    public void brokenImages() {
        LinksAndImagesPage page = new LinksAndImagesPage(driver()).open(ControlUrls.theInternet("broken_images"));

        assertThat(page.imageCount()).isEqualTo(3);
        assertThat(page.brokenImages()).hasSize(2);
    }

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class, description = "A made-up location for the page")
    public void geolocation() {
        String origin = ControlUrls.theInternet("").replaceAll("/+$", "");
        if (!BrowserFeatures.grantPermissions(driver(), origin, "geolocation")
                || !BrowserFeatures.fakeLocation(driver(), 13.0827, 80.2707)) {
            throw new SkipException("Location permission and position need Chrome or Edge (CDP); this browser has none");
        }

        GeolocationPage page = new GeolocationPage(driver()).open(ControlUrls.theInternet("geolocation")).whereAmI();

        assertThat(page.latitude()).isEqualTo(13.0827);
        assertThat(page.longitude()).isEqualTo(80.2707);
    }

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class, description = "Allow browser notifications for a site")
    public void notificationPermission() {
        String origin = ControlUrls.theInternet("").replaceAll("/+$", "");
        driver().get(ControlUrls.theInternet(""));
        if (!BrowserFeatures.grantPermissions(driver(), origin, "notifications")) {
            throw new SkipException("Granting permissions needs Chrome or Edge (CDP); this browser has none");
        }

        Object permission = ((JavascriptExecutor) driver()).executeScript("return Notification.permission;");

        assertThat(permission).isEqualTo("granted");
    }
}
