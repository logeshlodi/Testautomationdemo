package com.qa.testcase;

import static org.assertj.core.api.Assertions.assertThat;

import org.assertj.core.api.SoftAssertions;
import org.testng.annotations.Test;

import com.qa.base.TestBase;
import com.qa.model.Customer;
import com.qa.pages.SignupPage;
import com.qa.practice.AppUrls;

/**
 * Signup form: the Builder pattern for test data and soft assertions.
 *
 * <p>Soft assertions collect every failed check and report them together at the end
 * ({@code assertAll}), so one run tells you about all the wrong field messages, not just the
 * first. Use them for checks that are independent of each other; keep hard assertions for
 * a step the rest of the test needs, like "the page opened".
 */
public class SignupPageTest extends TestBase {

    private SignupPage openSignupPage() {
        return new SignupPage(driver()).open(AppUrls.localRegister());
    }

    @Test(groups = {"local", "smoke"}, description = "A complete form registers the customer")
    public void aCompleteFormRegisters() {
        Customer customer = Customer.builder().email("new.customer@example.com").newsletter(false).build();

        SignupPage page = openSignupPage().register(customer);

        assertThat(page.resultMessage()).isEqualTo("Your registration completed");
    }

    @Test(groups = {"local", "regression"}, description = "An empty form shows every required-field message")
    public void anEmptyFormShowsEveryMessage() {
        Customer empty = Customer.builder().gender("").firstName("").lastName("").email("").password("").build();

        SignupPage page = openSignupPage().register(empty);

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(page.fieldErrors()).contains("First name is required.");
        softly.assertThat(page.fieldErrors()).contains("Last name is required.");
        softly.assertThat(page.fieldErrors()).contains("Email is required.");
        softly.assertThat(page.fieldErrors()).anyMatch(message -> message.startsWith("Password must meet"));
        softly.assertAll();
    }

    @Test(groups = {"local", "regression"}, description = "Different passwords are rejected")
    public void passwordsMustMatch() {
        Customer customer = Customer.builder().confirmPassword("Something#Else1").build();

        SignupPage page = openSignupPage().register(customer);

        assertThat(page.fieldErrors()).containsExactly("The password and confirmation password do not match.");
    }
}
