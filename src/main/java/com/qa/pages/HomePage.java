package com.qa.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * The admin dashboard you land on after logging in.
 *
 * <p>This class was empty before, and the test looked the "NopCommerce News" card up itself
 * with {@code driver.findElement(...)}. Locators belong in page objects, so it moved here.
 */
public class HomePage extends BasePage {

    @FindBy(xpath = "//div[contains(@class,'card-title')][contains(normalize-space(.),'News')]")
    private WebElement newsCardTitle;

    @FindBy(css = "a[href*='logout'], a.logout")
    private WebElement logout;

    public HomePage(WebDriver driver) {
        super(driver);
    }

    HomePage waitUntilLoaded() {
        wait.until(ExpectedConditions.titleContains("Dashboard"));
        return this;
    }

    public String newsCardTitle() {
        return textOf(newsCardTitle);
    }

    public LoginPage logout() {
        click(logout);
        return new LoginPage(driver);
    }
}
