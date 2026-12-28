package io.github.logeshlodi.hybrid.pages.controls;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import io.github.logeshlodi.hybrid.pages.BasePage;

/**
 * Nested frames (the-internet.herokuapp.com/nested_frames): a frame "frame-top" holding three
 * frames, and a frame "frame-bottom".
 *
 * <p>The driver looks inside one document at a time. Switch into a frame by name, id, index or
 * element, step out one level with {@code parentFrame()}, or back to the top with
 * {@code defaultContent()}. Dec 2026: added for the controls examples.
 */
public class FramesPage extends BasePage {

    public FramesPage(WebDriver driver) {
        super(driver);
    }

    public FramesPage open(String url) {
        driver.get(url);
        wait.until(ExpectedConditions.presenceOfElementLocated(By.name("frame-top")));
        return this;
    }

    /** Text of a frame inside frame-top: "LEFT", "MIDDLE" or "RIGHT". Ends back on the top page. */
    public String textOfTopFrame(String name) {
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt("frame-top"));
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(name));
        String text = driver.findElement(By.tagName("body")).getText().trim();
        driver.switchTo().parentFrame();   // one level up: frame-top
        driver.switchTo().defaultContent(); // all the way up: the page itself
        return text;
    }

    /** Text of frame-bottom, a frame of the page itself: "BOTTOM". */
    public String textOfBottomFrame() {
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt("frame-bottom"));
        String text = driver.findElement(By.tagName("body")).getText().trim();
        driver.switchTo().defaultContent();
        return text;
    }
}
