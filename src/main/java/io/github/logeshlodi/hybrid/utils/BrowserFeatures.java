package io.github.logeshlodi.hybrid.utils;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WrapsDriver;
import org.openqa.selenium.chromium.HasCdp;

/**
 * Browser features that are not part of the WebDriver standard: permissions, a fake location,
 * where downloads go, and the page's local storage.
 *
 * <p>Dec 2026: added with the controls examples. Chrome and Edge expose these through the Chrome
 * DevTools Protocol (CDP), which Selenium 4 can call with {@link HasCdp#executeCdpCommand}.
 * Firefox and Safari have no CDP, so the methods return {@code false} there and the test decides
 * what to do (the controls tests skip with that reason). The browser from {@code DriverFactory} is
 * wrapped by the event listener, so the real driver is unwrapped first.
 */
public final class BrowserFeatures {

    private BrowserFeatures() {
    }

    /** The CDP connection of a Chrome or Edge browser; empty for other browsers and for a Grid. */
    public static Optional<HasCdp> cdp(WebDriver driver) {
        WebDriver raw = driver instanceof WrapsDriver wrapper ? wrapper.getWrappedDriver() : driver;
        return raw instanceof HasCdp cdp ? Optional.of(cdp) : Optional.empty();
    }

    /** Grants browser permissions (for example "geolocation", "notifications") to one site. */
    public static boolean grantPermissions(WebDriver driver, String origin, String... permissions) {
        return cdp(driver).map(cdp -> {
            cdp.executeCdpCommand("Browser.grantPermissions",
                    Map.of("origin", origin, "permissions", List.of(permissions)));
            return true;
        }).orElse(false);
    }

    /** Makes the page believe the computer is at this place (navigator.geolocation). */
    public static boolean fakeLocation(WebDriver driver, double latitude, double longitude) {
        return cdp(driver).map(cdp -> {
            cdp.executeCdpCommand("Emulation.setGeolocationOverride",
                    Map.of("latitude", latitude, "longitude", longitude, "accuracy", 1));
            return true;
        }).orElse(false);
    }

    /** Sends the browser's downloads to this folder, without a "Save as" question. */
    public static boolean downloadTo(WebDriver driver, Path folder) {
        return cdp(driver).map(cdp -> {
            cdp.executeCdpCommand("Browser.setDownloadBehavior",
                    Map.of("behavior", "allow", "downloadPath", folder.toAbsolutePath().toString()));
            return true;
        }).orElse(false);
    }

    /** Writes a value to the current site's localStorage (kept after a reload, unlike a JavaScript variable). */
    public static void setLocalStorage(WebDriver driver, String key, String value) {
        ((JavascriptExecutor) driver).executeScript("window.localStorage.setItem(arguments[0], arguments[1]);", key, value);
    }

    /** Reads a value from the current site's localStorage; null when it is not there. */
    public static String localStorage(WebDriver driver, String key) {
        return (String) ((JavascriptExecutor) driver).executeScript("return window.localStorage.getItem(arguments[0]);", key);
    }
}
