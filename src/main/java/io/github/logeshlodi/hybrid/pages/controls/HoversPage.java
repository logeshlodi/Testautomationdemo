package io.github.logeshlodi.hybrid.pages.controls;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;

import io.github.logeshlodi.hybrid.pages.BasePage;

/**
 * Hover menus (the-internet.herokuapp.com/hovers): a caption with a link appears only while the
 * mouse is over a picture. {@link Actions#moveToElement} moves the mouse there.
 * Dec 2026: added for the controls examples.
 */
public class HoversPage extends BasePage {

    public HoversPage(WebDriver driver) {
        super(driver);
    }

    public HoversPage open(String url) {
        driver.get(url);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".figure")));
        return this;
    }

    /** Hovers picture n (1-based) and returns its caption, e.g. "name: user1". */
    public String hoverAndReadCaption(int n) {
        List<WebElement> figures = driver.findElements(By.cssSelector(".figure"));
        WebElement figure = figures.get(n - 1);
        new Actions(driver).moveToElement(figure).perform();
        return wait.until(ExpectedConditions.visibilityOf(figure.findElement(By.cssSelector(".figcaption h5")))).getText().trim();
    }

    /** Captions are hidden until hovered. */
    public boolean captionIsShown(int n) {
        return driver.findElements(By.cssSelector(".figure .figcaption")).get(n - 1).isDisplayed();
    }
}
