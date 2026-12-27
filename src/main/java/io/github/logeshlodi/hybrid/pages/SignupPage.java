package io.github.logeshlodi.hybrid.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

import io.github.logeshlodi.hybrid.model.Customer;

/**
 * The store's "Register" page (Tricentis Demo Web Shop, practice copy in the tests).
 *
 * <p>This class was an empty placeholder. It now shows three page-object ideas the login page
 * does not: radio buttons, a method that takes a whole data object (built with
 * {@link Customer#builder()}), and reading several field errors at once for soft assertions.
 *
 * <p>Dec 2026: it was written for nopCommerce's register page, whose public demo now shows CI
 * browsers a Cloudflare check. It moved to demowebshop.tricentis.com, a public practice shop
 * that runs on nopCommerce too, so the ids (gender-male, FirstName, Email, register-button...)
 * and the result page are the same. That shop's form has no Company field and no Newsletter
 * check box, so those two steps went, and it says "Password is required." for an empty password.
 */
public class SignupPage extends BasePage {

    private static final By VISIBLE_ERROR = By.cssSelector(".field-validation-error");

    @FindBy(id = "gender-male")
    private WebElement genderMale;

    @FindBy(id = "gender-female")
    private WebElement genderFemale;

    @FindBy(id = "FirstName")
    private WebElement firstName;

    @FindBy(id = "LastName")
    private WebElement lastName;

    @FindBy(id = "Email")
    private WebElement email;

    @FindBy(id = "Password")
    private WebElement password;

    @FindBy(id = "ConfirmPassword")
    private WebElement confirmPassword;

    @FindBy(id = "register-button")
    private WebElement register;

    @FindBy(css = ".registration-result-page .result")
    private WebElement result;

    /** Field messages; the shop swaps "field-validation-valid" for "field-validation-error" to show one. */
    @FindBy(css = ".field-validation-error")
    private List<WebElement> fieldErrors;

    public SignupPage(WebDriver driver) {
        super(driver);
    }

    public SignupPage open(String url) {
        driver.get(url);
        wait.until(ExpectedConditions.visibilityOf(register));
        return this;
    }

    /** Fills every field from the data object and presses Register. */
    public SignupPage register(Customer customer) {
        switch (customer.gender()) {
            case "M" -> click(genderMale);
            case "F" -> click(genderFemale);
            default -> { /* gender is optional */ }
        }
        type(firstName, customer.firstName());
        type(lastName, customer.lastName());
        type(email, customer.email());
        type(password, customer.password());
        type(confirmPassword, customer.confirmPassword());
        click(register);
        // Wait for the answer: either the result page or at least one field error.
        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOf(result),
                ExpectedConditions.visibilityOfElementLocated(VISIBLE_ERROR)));
        return this;
    }

    public String resultMessage() {
        return textOf(result);
    }

    /** Every visible field error, e.g. "First name is required.". Empty when there are none. */
    public List<String> fieldErrors() {
        return fieldErrors.stream().filter(WebElement::isDisplayed)
                .map(WebElement::getText).map(String::trim).filter(text -> !text.isEmpty()).toList();
    }
}
