package io.github.logeshlodi.hybrid.pages.controls;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;

import io.github.logeshlodi.hybrid.pages.BasePage;

/**
 * A custom right-click menu (the-internet.herokuapp.com/context_menu): right-clicking the box
 * opens a JavaScript alert. Dec 2026: added for the controls examples.
 */
public class ContextMenuPage extends BasePage {

    public ContextMenuPage(WebDriver driver) {
        super(driver);
    }

    public ContextMenuPage open(String url) {
        driver.get(url);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("hot-spot")));
        return this;
    }

    /** Right-clicks the box and returns the alert's text, closing it. */
    public String rightClickBox() {
        new Actions(driver).contextClick(driver.findElement(By.id("hot-spot"))).perform();
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        String text = alert.getText();
        alert.accept();
        return text;
    }
}
