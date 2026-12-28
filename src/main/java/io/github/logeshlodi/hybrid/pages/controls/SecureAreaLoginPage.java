package io.github.logeshlodi.hybrid.pages.controls;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import io.github.logeshlodi.hybrid.pages.BasePage;

/**
 * Login forms and HTTP basic authentication on the-internet: {@code /login} (a form; the page
 * prints its practice login, tomsmith / SuperSecretPassword!) and {@code /basic_auth} (the browser's
 * own login box; the site's home page gives admin / admin).
 *
 * <p>The browser's basic-auth box is not part of the page and cannot be typed into. Put the user
 * and password in the address instead ({@code https://user:pass@host/...}), or, in Chrome and
 * Edge, register them with Selenium's {@code HasAuthentication}. Dec 2026: added for the controls examples.
 */
public class SecureAreaLoginPage extends BasePage {

    public SecureAreaLoginPage(WebDriver driver) {
        super(driver);
    }

    public SecureAreaLoginPage open(String url) {
        driver.get(url);
        return this;
    }

    /** Fills the login form and returns the flash message ("You logged into a secure area!" or an error). */
    public String logIn(String user, String password) {
        type(wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("username"))), user);
        type(driver.findElement(By.id("password")), password);
        click(driver.findElement(By.cssSelector("button[type='submit']")));
        return flash();
    }

    public SecureAreaLoginPage logOut() {
        click(wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("a[href='/logout']"))));
        return this;
    }

    public String flash() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("flash"))).getText().replace("×", "").trim();
    }

    /** The text of a page behind basic auth, once the browser got in. */
    public String paragraph() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("#content p"))).getText().trim();
    }
}
