package io.github.logeshlodi.hybrid.pages;

import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * The admin login page of the OrangeHRM demo (opensource-demo.orangehrmlive.com, or its copy in
 * the practice site).
 *
 * <p>What changed and why:
 * <ul>
 *   <li>It no longer extends the test base class. A page is not a test; it receives the driver.</li>
 *   <li>{@code login()} used to click Submit with the typing commented out, so it only "passed"
 *       because the demo pre-filled the fields. It now types both values.</li>
 *   <li>Actions return the page you land on (fluent page objects), so tests read as a flow.</li>
 *   <li>Dec 2026: the nopCommerce admin demo this page was written for now shows every CI browser
 *       a Cloudflare "Just a moment..." check, so the login flow never really ran on a live site.
 *       It moved to the OrangeHRM open-source demo, the best-known public admin-panel practice
 *       site: same lesson (admin login, dashboard, error messages), its locators below. OrangeHRM
 *       has no ids on its fields, so they are found by {@code name}, the next most stable choice.</li>
 * </ul>
 */
public class LoginPage extends BasePage {

    @FindBy(name = "username")
    private WebElement username;

    @FindBy(name = "password")
    private WebElement password;

    @FindBy(css = "button[type='submit']")
    private WebElement submit;

    /** The red box after a wrong login: "Invalid credentials". */
    @FindBy(css = ".oxd-alert-content-text")
    private WebElement errorAlert;

    /** The message under an empty field: "Required". */
    @FindBy(css = ".oxd-input-field-error-message")
    private WebElement fieldError;

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open(String url) {
        driver.get(url);
        wait.until(ExpectedConditions.visibilityOf(username));
        return this;
    }

    /** Kept from the original project: the title check is the first test a learner writes. */
    public String validateLoginPageTitle() {
        return getTitle();
    }

    /** Logs in with good credentials and returns the dashboard. */
    public HomePage login(String user, String pwd) {
        submitCredentials(user, pwd);
        return new HomePage(driver).waitUntilLoaded();
    }

    /** Logs in with bad credentials and stays on this page, so the test can read the error. */
    public LoginPage loginExpectingError(String user, String pwd) {
        submitCredentials(user, pwd);
        return this;
    }

    /**
     * The message shown after a failed login: the alert box or the field error.
     * OrangeHRM adds each one to the page only when it shows it, so "not there yet" is normal.
     */
    public String errorMessage() {
        wait.until(d -> isShown(errorAlert) || isShown(fieldError));
        return isShown(errorAlert) ? textOf(errorAlert) : textOf(fieldError);
    }

    private static boolean isShown(WebElement element) {
        try {
            return element.isDisplayed();
        } catch (NoSuchElementException | StaleElementReferenceException e) {
            return false;
        }
    }

    private void submitCredentials(String user, String pwd) {
        type(username, user);
        type(password, pwd);
        click(submit);
    }
}
