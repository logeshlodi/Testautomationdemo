package io.github.logeshlodi.hybrid.pages.controls;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;

import io.github.logeshlodi.hybrid.pages.BasePage;

/**
 * Keyboard keys (the-internet.herokuapp.com/key_presses): the page names the last key pressed.
 * Send a special key with {@link Keys}, to an element or with {@link Actions} to whatever has the
 * focus. Dec 2026: added for the controls examples.
 */
public class KeyPressesPage extends BasePage {

    public KeyPressesPage(WebDriver driver) {
        super(driver);
    }

    public KeyPressesPage open(String url) {
        driver.get(url);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("target")));
        return this;
    }

    /** Sends the key to the input box. */
    public KeyPressesPage pressInBox(Keys key) {
        driver.findElement(By.id("target")).sendKeys(key);
        return this;
    }

    /** Presses a key with the Actions API (keyDown and keyUp), as a user would anywhere on the page. */
    public KeyPressesPage pressWithActions(Keys key) {
        driver.findElement(By.id("target")).click();
        new Actions(driver).keyDown(key).keyUp(key).perform();
        return this;
    }

    /** "You entered: TAB". */
    public String result() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("result"))).getText().trim();
    }
}
