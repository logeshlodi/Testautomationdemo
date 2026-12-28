package io.github.logeshlodi.hybrid.pages.controls;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import io.github.logeshlodi.hybrid.pages.BasePage;

/**
 * JavaScript alert, confirm and prompt (the-internet.herokuapp.com/javascript_alerts).
 *
 * <p>These dialogs belong to the browser, not the page: no locator reaches them. Wait for one with
 * {@code alertIsPresent()}, then accept, dismiss or type into it. Until it is closed, every other
 * command fails with UnhandledAlertException. Dec 2026: added for the controls examples.
 */
public class AlertsPage extends BasePage {

    public AlertsPage(WebDriver driver) {
        super(driver);
    }

    public AlertsPage open(String url) {
        driver.get(url);
        // #result is empty, so invisible, until a dialog has been answered: wait for a button instead.
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("button[onclick='jsAlert()']")));
        return this;
    }

    /** Clicks a button and returns the alert it opens. kind: jsAlert, jsConfirm or jsPrompt. */
    private Alert openDialog(String kind) {
        click(driver.findElement(By.cssSelector("button[onclick='" + kind + "()']")));
        return wait.until(ExpectedConditions.alertIsPresent());
    }

    /** Opens the simple alert, returns its text and presses OK. */
    public String acceptAlert() {
        Alert alert = openDialog("jsAlert");
        String text = alert.getText();
        alert.accept();
        return text;
    }

    public AlertsPage confirm(boolean ok) {
        Alert alert = openDialog("jsConfirm");
        if (ok) {
            alert.accept();
        } else {
            alert.dismiss();
        }
        return this;
    }

    public AlertsPage answerPrompt(String answer) {
        Alert alert = openDialog("jsPrompt");
        alert.sendKeys(answer);
        alert.accept();
        return this;
    }

    /** What the page wrote after the dialog closed, e.g. "You clicked: Ok". */
    public String result() {
        return driver.findElement(By.id("result")).getText().trim();
    }
}
