package com.qa.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

import com.qa.model.Customer;

/**
 * The store's "Register" page (nopCommerce field ids, practice copy in the tests).
 *
 * <p>This class was an empty placeholder. It now shows three page-object ideas the login page
 * does not: radio buttons and checkboxes, a method that takes a whole data object (built with
 * {@link Customer#builder()}), and reading several field errors at once for soft assertions.
 */
public class SignupPage extends BasePage {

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

    @FindBy(id = "Company")
    private WebElement company;

    @FindBy(id = "Newsletter")
    private WebElement newsletter;

    @FindBy(id = "Password")
    private WebElement password;

    @FindBy(id = "ConfirmPassword")
    private WebElement confirmPassword;

    @FindBy(id = "register-button")
    private WebElement register;

    @FindBy(css = ".registration-result-page .result")
    private WebElement result;

    @FindBy(css = ".field-validation-error:not(.hidden)")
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
        type(company, customer.company());
        if (newsletter.isSelected() != customer.newsletter()) {
            click(newsletter);
        }
        type(password, customer.password());
        type(confirmPassword, customer.confirmPassword());
        click(register);
        // Wait for the server-style answer: either the result page or at least one field error.
        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOf(result),
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".field-validation-error:not(.hidden)"))));
        return this;
    }

    public String resultMessage() {
        return textOf(result);
    }

    /** Every visible field error, e.g. "First name is required.". Empty when there are none. */
    public List<String> fieldErrors() {
        return fieldErrors.stream().map(WebElement::getText).map(String::trim).toList();
    }

    public boolean isNewsletterChecked() {
        return newsletter.isSelected();
    }
}
