package io.github.logeshlodi.hybrid.pages.controls;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import io.github.logeshlodi.hybrid.pages.BasePage;

/**
 * A native multi-select ({@code <select multiple>}) on Selenium's formPage.html, which also has
 * text areas with text in them. Dec 2026: added for the controls examples.
 */
public class MultiSelectPage extends BasePage {

    private static final By MULTI = By.id("multi");
    private static final By TEXTAREA_WITH_TEXT = By.id("withText");

    public MultiSelectPage(WebDriver driver) {
        super(driver);
    }

    public MultiSelectPage open(String url) {
        driver.get(url);
        wait.until(ExpectedConditions.presenceOfElementLocated(MULTI));
        return this;
    }

    private Select multi() {
        return new Select(driver.findElement(MULTI));
    }

    public boolean isMultiple() {
        return multi().isMultiple();
    }

    public List<String> selected() {
        return multi().getAllSelectedOptions().stream().map(WebElement::getText).map(String::trim).toList();
    }

    public MultiSelectPage select(String visibleText) {
        multi().selectByVisibleText(visibleText);
        return this;
    }

    public MultiSelectPage deselect(String visibleText) {
        multi().deselectByVisibleText(visibleText);
        return this;
    }

    /** deselectAll() works only on a multi-select; on a single one it throws. */
    public MultiSelectPage deselectAll() {
        multi().deselectAll();
        return this;
    }

    /** A text area that already holds text: clear() then sendKeys() replaces it. */
    public String replaceTextareaText(String text) {
        WebElement area = driver.findElement(TEXTAREA_WITH_TEXT);
        area.clear();
        area.sendKeys(text);
        return area.getDomProperty("value");
    }
}
