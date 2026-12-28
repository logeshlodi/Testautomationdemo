package io.github.logeshlodi.hybrid.pages.controls;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import io.github.logeshlodi.hybrid.pages.BasePage;

/**
 * Waiting for things that come and go: the-internet's dynamic loading pages (an element hidden
 * until a loading bar ends, or not in the page at all until then) and dynamic controls (a check
 * box removed, a disabled box enabled, both after a server call).
 *
 * <p>The lesson: wait for the state the next step needs (visible, gone, enabled), never a fixed
 * sleep. Dec 2026: added for the controls examples.
 */
public class DynamicPage extends BasePage {

    public DynamicPage(WebDriver driver) {
        super(driver);
    }

    public DynamicPage open(String url) {
        driver.get(url);
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("content")));
        return this;
    }

    /** Dynamic loading: press Start, wait until the loading bar is gone and "Hello World!" is shown. */
    public String startAndWaitForText() {
        click(driver.findElement(By.cssSelector("#start button")));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("loading")));
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("finish"))).getText().trim();
    }

    /** Dynamic controls: press Remove and wait until the check box is no longer in the page. */
    public String removeCheckboxAndWait() {
        click(driver.findElement(By.cssSelector("#checkbox-example button")));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("checkbox")));
        return message("#checkbox-example");
    }

    /** Dynamic controls: press Enable and wait until the text box can be typed in. */
    public DynamicPage enableInputAndType(String text) {
        click(driver.findElement(By.cssSelector("#input-example button")));
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("#input-example input"))).sendKeys(text);
        return this;
    }

    public String inputValue() {
        return driver.findElement(By.cssSelector("#input-example input")).getDomProperty("value");
    }

    public String inputMessage() {
        return message("#input-example");
    }

    private String message(String form) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(form + " #message"))).getText().trim();
    }
}
