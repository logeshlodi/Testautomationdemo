package io.github.logeshlodi.hybrid.pages.controls;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;

import io.github.logeshlodi.hybrid.pages.BasePage;

/**
 * A tooltip: jQuery UI's demo (jqueryui.com/resources/demos/tooltip/default.html). The text is in the
 * field's title attribute; on hover the page shows it in a new element. Dec 2026: added for the
 * controls examples.
 */
public class TooltipPage extends BasePage {

    private static final By AGE = By.id("age");

    public TooltipPage(WebDriver driver) {
        super(driver);
    }

    public TooltipPage open(String url) {
        driver.get(url);
        wait.until(ExpectedConditions.visibilityOfElementLocated(AGE));
        return this;
    }

    /** Moves the mouse over the Age field and reads the tooltip that appears. */
    public String hoverAgeAndReadTooltip() {
        new Actions(driver).moveToElement(driver.findElement(AGE)).perform();
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".ui-tooltip .ui-tooltip-content")))
                .getText().trim();
    }
}
