package io.github.logeshlodi.hybrid.pages.controls;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;

import io.github.logeshlodi.hybrid.pages.BasePage;

/**
 * A slider (the-internet.herokuapp.com/horizontal_slider): 0 to 5 in steps of 0.5, the value shown
 * next to it. Two ways to move it: keys, or dragging the handle with {@link Actions}.
 * Dec 2026: added for the controls examples.
 */
public class SliderPage extends BasePage {

    private static final By SLIDER = By.cssSelector("input[type='range']");

    public SliderPage(WebDriver driver) {
        super(driver);
    }

    public SliderPage open(String url) {
        driver.get(url);
        wait.until(ExpectedConditions.visibilityOfElementLocated(SLIDER));
        return this;
    }

    /** Each Arrow Right is one step (0.5). */
    public SliderPage pressRight(int times) {
        WebElement slider = driver.findElement(SLIDER);
        for (int i = 0; i < times; i++) {
            slider.sendKeys(Keys.ARROW_RIGHT);
        }
        return this;
    }

    /** Drags the handle from the middle to the right end: the value becomes the maximum. */
    public SliderPage dragToTheEnd() {
        WebElement slider = driver.findElement(SLIDER);
        new Actions(driver).clickAndHold(slider).moveByOffset(slider.getSize().getWidth() / 2, 0).release().perform();
        return this;
    }

    public String shownValue() {
        return driver.findElement(By.id("range")).getText().trim();
    }
}
