package io.github.logeshlodi.hybrid.pages.controls;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import io.github.logeshlodi.hybrid.pages.BasePage;

/**
 * A modal confirmation dialog: jQuery UI's demo (jqueryui.com/resources/demos/dialog/modal-confirmation.html).
 *
 * <p>Unlike a JavaScript alert, a modal is part of the page: find its buttons like any element.
 * While it is open, an overlay covers the rest of the page. Dec 2026: added for the controls examples.
 */
public class ModalDialogPage extends BasePage {

    private static final By DIALOG = By.cssSelector(".ui-dialog");

    public ModalDialogPage(WebDriver driver) {
        super(driver);
    }

    public ModalDialogPage open(String url) {
        driver.get(url);
        wait.until(ExpectedConditions.visibilityOfElementLocated(DIALOG));
        return this;
    }

    public String title() {
        return driver.findElement(By.cssSelector(".ui-dialog .ui-dialog-title")).getText().trim();
    }

    public boolean overlayIsShown() {
        return !driver.findElements(By.cssSelector(".ui-widget-overlay")).isEmpty();
    }

    /** Presses a button of the dialog by its text, for example "Cancel", and waits until it closes. */
    public ModalDialogPage press(String button) {
        click(driver.findElement(By.xpath("//div[contains(@class,'ui-dialog-buttonset')]/button[normalize-space()='" + button + "']")));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(DIALOG));
        return this;
    }

    public boolean isOpen() {
        return driver.findElements(DIALOG).stream().anyMatch(org.openqa.selenium.WebElement::isDisplayed);
    }
}
