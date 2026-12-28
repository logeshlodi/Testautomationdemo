package io.github.logeshlodi.hybrid.pages.controls;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import io.github.logeshlodi.hybrid.pages.BasePage;

/**
 * An in-page notification (the-internet.herokuapp.com/notification_message_rendered): each click
 * reloads the page with a message that is, at random, "Action successful" or "Action unsuccesful,
 * please try again". The test cannot know which one, so it checks the message is one of them: the
 * lesson for any page whose output is not fixed. Dec 2026: added for the controls examples.
 */
public class NotificationMessagePage extends BasePage {

    public NotificationMessagePage(WebDriver driver) {
        super(driver);
    }

    public NotificationMessagePage open(String url) {
        driver.get(url);
        wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Click here")));
        return this;
    }

    public String clickAndReadMessage() {
        org.openqa.selenium.WebElement link = driver.findElement(By.linkText("Click here"));
        click(link);
        // The click loads the page again: wait until the old page is gone, or the old message is read.
        wait.until(ExpectedConditions.stalenessOf(link));
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("flash"))).getText().replace("×", "").trim();
    }
}
