package io.github.logeshlodi.hybrid.pages.controls;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import io.github.logeshlodi.hybrid.pages.BasePage;

/**
 * Geolocation (the-internet.herokuapp.com/geolocation): "Where am I?" asks the browser for its
 * position and prints it. The test gives the browser a made-up position first (see
 * {@code BrowserFeatures.fakeLocation}), so the answer is known. Dec 2026: added for the controls examples.
 */
public class GeolocationPage extends BasePage {

    public GeolocationPage(WebDriver driver) {
        super(driver);
    }

    public GeolocationPage open(String url) {
        driver.get(url);
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("#content button")));
        return this;
    }

    public GeolocationPage whereAmI() {
        click(driver.findElement(By.cssSelector("#content button")));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("lat-value")));
        return this;
    }

    public double latitude() {
        return Double.parseDouble(driver.findElement(By.id("lat-value")).getText().trim());
    }

    public double longitude() {
        return Double.parseDouble(driver.findElement(By.id("long-value")).getText().trim());
    }
}
