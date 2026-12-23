package com.qa.pages;

import java.time.Duration;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.qa.config.Config;

/**
 * Shared plumbing for page objects: the driver, an explicit wait and small safe actions.
 *
 * <p>Why: every page needs "wait until it is there, then act". Writing that once keeps page
 * objects short (DRY) and replaces the old global implicit wait, which slowed every failed
 * lookup and could not wait for "clickable" or "text present".
 */
public abstract class BasePage {

    private static final Logger LOG = LogManager.getLogger(BasePage.class);

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Config.getInt("explicit.wait.seconds", 10)));
        // Fills the @FindBy fields with lazy proxies: each use looks the element up again,
        // so a re-rendered page does not leave a stale element behind.
        PageFactory.initElements(driver, this);
    }

    /**
     * Opens a URL, trying once more if the browser's renderer did not answer in time.
     *
     * <p>Why: a fresh Edge on GitHub's Linux runners sometimes hangs on its very first page load
     * ("Timed out receiving message from renderer"), while the same page loads at once on the next
     * try. That is the browser starting up, not the page under test, so one retry is fair. Any
     * other timeout, or a second one, still fails the test.
     */
    protected void navigate(String url) {
        try {
            driver.get(url);
        } catch (TimeoutException e) {
            if (e.getMessage() == null || !e.getMessage().contains("receiving message from renderer")) {
                throw e;
            }
            LOG.warn("The browser did not answer while loading {}; trying once more", url);
            driver.get(url);
        }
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
