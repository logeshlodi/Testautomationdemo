package io.github.logeshlodi.hybrid.pages.controls;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import io.github.logeshlodi.hybrid.pages.BasePage;

/**
 * A form inside an iframe (www.selenium.dev/selenium/web/iframes.html, frame "iframe1" shows
 * formPage.html). Fill and submit it without leaving the frame, then check where the frame went.
 * Dec 2026: added for the controls examples.
 */
public class IframeFormPage extends BasePage {

    public IframeFormPage(WebDriver driver) {
        super(driver);
    }

    public IframeFormPage open(String url) {
        driver.get(url);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("iframe_page_heading")));
        return this;
    }

    /** Switches into the frame by its id, types into the form and submits it. Stays in the frame. */
    public IframeFormPage submitFormInFrame(String email, String age) {
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(By.id("iframe1")));
        type(wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("email"))), email);
        type(driver.findElement(By.id("age")), age);
        click(driver.findElement(By.id("submitButton")));
        return this;
    }

    /** The address of the document the driver is in now (the frame's, not the page's). */
    public String currentDocumentAddress() {
        wait.until(d -> String.valueOf(((JavascriptExecutor) d).executeScript("return document.location.href"))
                .contains("resultPage"));
        return String.valueOf(((JavascriptExecutor) driver).executeScript("return document.location.href"));
    }

    /** Back to the page: its heading is readable again. */
    public String leaveFrameAndReadHeading() {
        driver.switchTo().defaultContent();
        return driver.findElement(By.id("iframe_page_heading")).getText().trim();
    }
}
