package io.github.logeshlodi.hybrid.pages;

import java.util.List;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * The admin dashboard you land on after logging in.
 *
 * <p>This class was empty before, and the test looked the dashboard card up itself
 * with {@code driver.findElement(...)}. Locators belong in page objects, so it moved here.
 *
 * <p>Dec 2026: the dashboard is now OrangeHRM's (see {@link LoginPage} for why). Its browser
 * title stays "OrangeHRM" after login, so "loaded" means the address ends in the dashboard
 * and the page header says "Dashboard". The card the test checks is "Quick Launch" (it was
 * nopCommerce's "NopCommerce News"); it is still found by XPath on its visible text.
 */
public class HomePage extends BasePage {

    @FindBy(css = ".oxd-topbar-header-breadcrumb h6")
    private WebElement header;

    @FindBy(xpath = "//div[contains(@class,'orangehrm-dashboard-widget-name')]/p[normalize-space(.)='Quick Launch']")
    private WebElement quickLaunchCardTitle;

    @FindBy(css = ".orangehrm-dashboard-widget-name p")
    private List<WebElement> cardTitles;

    /** The user menu at the top right; Logout is inside it. */
    @FindBy(css = ".oxd-userdropdown-tab")
    private WebElement userMenu;

    @FindBy(css = "a[href*='logout']")
    private WebElement logout;

    public HomePage(WebDriver driver) {
        super(driver);
    }

    HomePage waitUntilLoaded() {
        wait.until(ExpectedConditions.urlContains("/dashboard"));
        wait.until(ExpectedConditions.textToBePresentInElement(header, "Dashboard"));
        return this;
    }

    /** The page header, "Dashboard". */
    public String headerText() {
        return textOf(header);
    }

    public String quickLaunchCardTitle() {
        return textOf(quickLaunchCardTitle);
    }

    /** Every card title on the dashboard, e.g. "Time at Work", "My Actions", "Quick Launch". */
    public List<String> cardTitles() {
        // The cards load after the page, one by one: wait until there is at least one, all shown.
        wait.until(d -> !cardTitles.isEmpty() && cardTitles.stream().allMatch(WebElement::isDisplayed));
        return cardTitles.stream().map(WebElement::getText).map(String::trim).toList();
    }

    public LoginPage logout() {
        click(userMenu);
        click(logout);
        return new LoginPage(driver);
    }
}
