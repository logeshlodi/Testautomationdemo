package io.github.logeshlodi.hybrid.pages.controls;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;

import io.github.logeshlodi.hybrid.pages.BasePage;

/**
 * Double-click and right-click (context click) with {@link Actions}, on Test Pages' JavaScript
 * events page (testpages.eviltester.com/pages/interaction/javascript-events/): each button
 * reacts to one kind of event and writes a status under itself.
 * Dec 2026: added for the controls examples.
 */
public class MouseActionsPage extends BasePage {

    public MouseActionsPage(WebDriver driver) {
        super(driver);
    }

    public MouseActionsPage open(String url) {
        driver.get(url);
        wait.until(ExpectedConditions.elementToBeClickable(By.id("ondoubleclick")));
        return this;
    }

    public MouseActionsPage doubleClickButton() {
        new Actions(driver).doubleClick(driver.findElement(By.id("ondoubleclick"))).perform();
        return this;
    }

    public MouseActionsPage rightClickButton() {
        new Actions(driver).contextClick(driver.findElement(By.id("oncontextmenu"))).perform();
        return this;
    }

    public MouseActionsPage hoverButton() {
        new Actions(driver).moveToElement(driver.findElement(By.id("onmouseover"))).perform();
        return this;
    }

    /** The status under a button, e.g. statusOf("ondoubleclick"); empty until its event fired. */
    public String statusOf(String buttonId) {
        By status = By.id(buttonId + "status");
        wait.until(d -> !d.findElement(status).getText().isBlank());
        return driver.findElement(status).getText().trim();
    }
}
