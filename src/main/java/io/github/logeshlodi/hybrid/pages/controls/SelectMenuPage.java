package io.github.logeshlodi.hybrid.pages.controls;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import io.github.logeshlodi.hybrid.pages.BasePage;

/**
 * A custom dropdown: jQuery UI's selectmenu demo (jqueryui.com/resources/demos/selectmenu/default.html).
 *
 * <p>The page hides the real {@code <select>} and shows a button and a list built from spans and
 * list items, like React-select or Angular Material. Selenium's {@code Select} class cannot help
 * there: open the button, then click the item by its text. Dec 2026: added for the controls examples.
 */
public class SelectMenuPage extends BasePage {

    private static final By SPEED_BUTTON = By.id("speed-button");

    public SelectMenuPage(WebDriver driver) {
        super(driver);
    }

    public SelectMenuPage open(String url) {
        driver.get(url);
        wait.until(ExpectedConditions.elementToBeClickable(SPEED_BUTTON));
        return this;
    }

    /** Opens the "Select a speed" menu and clicks the item with this text. */
    public SelectMenuPage chooseSpeed(String speed) {
        click(driver.findElement(SPEED_BUTTON));
        By item = By.xpath("//ul[@id='speed-menu']/li/div[normalize-space()='" + speed + "']");
        click(wait.until(ExpectedConditions.visibilityOfElementLocated(item)));
        return this;
    }

    /** The text the button shows, which is the chosen item. */
    public String selectedSpeed() {
        return driver.findElement(By.cssSelector("#speed-button .ui-selectmenu-text")).getText().trim();
    }

    /** The hidden native select keeps the same value, which a form would send. */
    public String hiddenSelectValue() {
        return driver.findElement(By.id("speed")).getDomProperty("value");
    }
}
