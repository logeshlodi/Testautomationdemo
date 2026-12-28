package io.github.logeshlodi.hybrid.pages.controls;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;

import io.github.logeshlodi.hybrid.pages.BasePage;

/**
 * Scrolling and infinite scroll (the-internet.herokuapp.com/infinite_scroll): new paragraphs are
 * added each time the page is scrolled to the bottom.
 *
 * <p>Two ways to scroll: JavaScript ({@code window.scrollTo}) and the Actions wheel API of
 * Selenium 4 ({@code scrollToElement}, {@code scrollByAmount}). Dec 2026: added for the controls examples.
 */
public class InfiniteScrollPage extends BasePage {

    private static final By ADDED = By.cssSelector(".jscroll-added");

    public InfiniteScrollPage(WebDriver driver) {
        super(driver);
    }

    public InfiniteScrollPage open(String url) {
        driver.get(url);
        wait.until(ExpectedConditions.presenceOfElementLocated(ADDED));
        return this;
    }

    public int paragraphs() {
        return driver.findElements(ADDED).size();
    }

    /** Scrolls to the bottom with JavaScript and waits until a new paragraph is added. */
    public InfiniteScrollPage scrollToBottomAndWaitForMore() {
        int before = paragraphs();
        // Scroll again on every check: when the page is no taller than the window, one scroll fires
        // no "scroll" event, and the page only loads more on that event.
        wait.until(d -> {
            ((JavascriptExecutor) d).executeScript("window.scrollTo(0, document.body.scrollHeight);"
                    + "window.dispatchEvent(new Event('scroll'));");
            return paragraphs() > before;
        });
        return this;
    }

    /** Scrolls the last paragraph into view with the Actions wheel API. */
    public InfiniteScrollPage scrollToLastParagraph() {
        java.util.List<WebElement> all = driver.findElements(ADDED);
        new Actions(driver).scrollToElement(all.get(all.size() - 1)).perform();
        return this;
    }

    /** How far down the page is scrolled, in pixels. */
    public long scrollY() {
        return ((Number) ((JavascriptExecutor) driver).executeScript("return window.pageYOffset;")).longValue();
    }
}
