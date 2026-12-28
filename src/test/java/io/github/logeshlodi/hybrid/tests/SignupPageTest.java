package io.github.logeshlodi.hybrid.tests;

import static org.assertj.core.api.Assertions.assertThat;

import org.assertj.core.api.SoftAssertions;
import org.testng.annotations.Test;

import io.github.logeshlodi.hybrid.base.TestBase;
import io.github.logeshlodi.hybrid.model.Customer;
import io.github.logeshlodi.hybrid.pages.SignupPage;
import io.github.logeshlodi.hybrid.practice.AppUrls;
import io.github.logeshlodi.hybrid.testdata.CustomerFactory;

/**
 * Signup form: test data from a factory and soft assertions.
 *
 * <p>Soft assertions collect every failed check and report them together at the end
 * ({@code assertAll}), so one run tells you about all the wrong field messages, not just the
 * first. Use them for checks that are independent of each other; keep hard assertions for
 * a step the rest of the test needs, like "the page opened".
 *
 * <p>Dec 2026: the live form is the Tricentis Demo Web Shop's register page (nopCommerce's own
 * demo shows CI browsers a Cloudflare check), in group "live" next to the local copy. A real shop
 * keeps every account it registers, so the complete form uses a new made-up address on the
 * reserved example.com domain each run (no mail is ever delivered there); the same address twice
 * would get "The specified email already exists".
 *
 * <p>Dec 2026: the data comes from {@link CustomerFactory} (Datafaker names, unique example.com
 * addresses, a logged seed), so each test asks for the kind of customer it needs.
 */
public class SignupPageTest extends TestBase {

    private SignupPage openSignupPage() {
        return new SignupPage(driver()).open(AppUrls.register());
    }

    @Test(groups = {"local", "live", "smoke"}, description = "A complete form registers the customer")
    public void aCompleteFormRegisters() {
        Customer customer = CustomerFactory.valid();

        SignupPage page = openSignupPage().register(customer);

        assertThat(page.resultMessage()).isEqualTo("Your registration completed");
    }

    @Test(groups = {"local", "live", "regression"}, description = "An empty form shows every required-field message")
    public void anEmptyFormShowsEveryMessage() {
        Customer empty = CustomerFactory.blank();

        SignupPage page = openSignupPage().register(empty);

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(page.fieldErrors()).contains("First name is required.");
        softly.assertThat(page.fieldErrors()).contains("Last name is required.");
        softly.assertThat(page.fieldErrors()).contains("Email is required.");
        softly.assertThat(page.fieldErrors()).contains("Password is required.");
        softly.assertAll();
    }

    @Test(groups = {"local", "live", "regression"}, description = "Different passwords are rejected")
    public void passwordsMustMatch() {
        Customer customer = CustomerFactory.withMismatchedPasswords();

        SignupPage page = openSignupPage().register(customer);

        assertThat(page.fieldErrors()).containsExactly("The password and confirmation password do not match.");
    }
}
