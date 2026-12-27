package io.github.logeshlodi.hybrid.pages;

import java.time.Duration;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.logeshlodi.hybrid.config.Config;

/**
 * Shared plumbing for page objects: the driver, an explicit wait and small safe actions.
 *
 * <p>Why: every page needs "wait until it is there, then act". Writing that once keeps page
 * objects short (DRY) and replaces the old global implicit wait, which slowed every failed
 * lookup and could not wait for "clickable" or "text present".
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Config.getInt("explicit.wait.seconds", 10)));
        // Fills the @FindBy fields with lazy proxies: each use looks the element up again,
        // so a re-rendered page does not leave a stale element behind.
        PageFactory.initElements(driver, this);
    }

    protected void click(WebElement element) {
        wait.until(ExpectedConditions.elementToBeClickable(element)).click();
    }

    protected void type(WebElement element, String text) {
        WebElement field = wait.until(ExpectedConditions.visibilityOf(element));
        field.clear();
        field.sendKeys(text);
    }

    protected String textOf(WebElement element) {
        return wait.until(ExpectedConditions.visibilityOf(element)).getText().trim();
    }

    public String getTitle() {
        return driver.getTitle();
    }
}
