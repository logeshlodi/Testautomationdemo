package com.qa.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * The admin login page (nopCommerce admin demo, or its copy in the practice site).
 *
 * <p>What changed and why:
 * <ul>
 *   <li>It no longer extends the test base class. A page is not a test; it receives the driver.</li>
 *   <li>{@code login()} used to click Submit with the typing commented out, so it only "passed"
 *       because the demo pre-filled the fields. It now types both values.</li>
 *   <li>Locators use {@code id} instead of {@code //*[@id='Email']}: shorter, faster, same element.</li>
 *   <li>Actions return the page you land on (fluent page objects), so tests read as a flow.</li>
 * </ul>
 */
public class LoginPage extends BasePage {

    @FindBy(id = "Email")
    private WebElement email;

    @FindBy(id = "Password")
    private WebElement password;

    @FindBy(css = "button[type='submit']")
    private WebElement submit;

    @FindBy(css = ".validation-summary-errors")
    private WebElement errorSummary;

    @FindBy(id = "Email-error")
    private WebElement emailError;

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open(String url) {
        driver.get(url);
        wait.until(ExpectedConditions.visibilityOf(email));
        return this;
    }

    /** Kept from the original project: the title check is the first test a learner writes. */
    public String validateLoginPageTitle() {
        return getTitle();
    }

    /** Logs in with good credentials and returns the dashboard. */
    public HomePage login(String username, String pwd) {
        submitCredentials(username, pwd);
        return new HomePage(driver).waitUntilLoaded();
    }

    /** Logs in with bad credentials and stays on this page, so the test can read the error. */
    public LoginPage loginExpectingError(String username, String pwd) {
        submitCredentials(username, pwd);
        return this;
    }

    /** The message shown after a failed login: the summary box or the email field error. */
    public String errorMessage() {
        wait.until(d -> errorSummary.isDisplayed() || emailError.isDisplayed());
        return errorSummary.isDisplayed() ? textOf(errorSummary) : textOf(emailError);
    }

    private void submitCredentials(String username, String pwd) {
        type(email, username);
        type(password, pwd);
        click(submit);
    }
}
