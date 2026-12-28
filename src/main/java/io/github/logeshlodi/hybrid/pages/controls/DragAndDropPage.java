package io.github.logeshlodi.hybrid.pages.controls;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;

import io.github.logeshlodi.hybrid.pages.BasePage;

/**
 * Drag and drop: jQuery UI's droppable demo (jqueryui.com/resources/demos/droppable/default.html).
 *
 * <p>jQuery UI listens to mouse events, so Selenium's {@link Actions#dragAndDrop} works. (A page
 * built on the HTML5 drag-and-drop API does not react to those mouse events; that needs a
 * JavaScript helper instead.) Dec 2026: added for the controls examples.
 */
public class DragAndDropPage extends BasePage {

    private static final By DRAGGABLE = By.id("draggable");
    private static final By DROPPABLE = By.id("droppable");

    public DragAndDropPage(WebDriver driver) {
        super(driver);
    }

    public DragAndDropPage open(String url) {
        driver.get(url);
        wait.until(ExpectedConditions.visibilityOfElementLocated(DRAGGABLE));
        return this;
    }

    public DragAndDropPage dragOntoTarget() {
        new Actions(driver).dragAndDrop(driver.findElement(DRAGGABLE), driver.findElement(DROPPABLE)).perform();
        return this;
    }

    /** "Drop here" before, "Dropped!" after. */
    public String targetText() {
        return driver.findElement(By.cssSelector("#droppable p")).getText().trim();
    }
}
