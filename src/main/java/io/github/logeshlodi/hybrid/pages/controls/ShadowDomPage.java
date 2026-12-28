package io.github.logeshlodi.hybrid.pages.controls;

import org.openqa.selenium.By;
import org.openqa.selenium.SearchContext;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import io.github.logeshlodi.hybrid.pages.BasePage;

/**
 * Shadow DOM (the-internet.herokuapp.com/shadowdom): a web component {@code <my-paragraph>} keeps
 * its own HTML in a shadow root.
 *
 * <p>A normal locator does not see inside a shadow root. {@code getShadowRoot()} (Selenium 4)
 * returns a {@link SearchContext} to search in it, with CSS selectors only (no XPath). The text a
 * component shows can still be outside it: a "slot" displays the host's own children.
 * Dec 2026: added for the controls examples.
 */
public class ShadowDomPage extends BasePage {

    private static final By HOST = By.tagName("my-paragraph");

    public ShadowDomPage(WebDriver driver) {
        super(driver);
    }

    public ShadowDomPage open(String url) {
        driver.get(url);
        wait.until(ExpectedConditions.presenceOfElementLocated(HOST));
        return this;
    }

    /** The name of the slot inside the first component's shadow root: "my-text". */
    public String slotNameInsideShadowRoot() {
        SearchContext shadow = driver.findElement(HOST).getShadowRoot();
        return shadow.findElement(By.cssSelector("p slot")).getDomAttribute("name");
    }

    /** The text the first component shows through its slot (it is the host's child, outside the shadow root). */
    public String slottedText() {
        return driver.findElement(By.cssSelector("my-paragraph span[slot='my-text']")).getText().trim();
    }

    /** From the page, a CSS selector does not reach the slot inside the shadow root. */
    public boolean slotIsVisibleToNormalLocators() {
        return !driver.findElements(By.cssSelector("my-paragraph slot")).isEmpty();
    }
}
