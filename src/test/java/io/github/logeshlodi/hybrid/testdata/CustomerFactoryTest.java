package io.github.logeshlodi.hybrid.testdata;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashSet;
import java.util.Set;

import org.testng.annotations.Test;

import io.github.logeshlodi.hybrid.model.Customer;

/** Framework test (no browser): the data factory makes safe, unique data that the form accepts. */
public class CustomerFactoryTest {

    @Test(groups = "unit")
    public void aValidCustomerPassesTheFormRules() {
        Customer customer = CustomerFactory.valid();

        assertThat(customer.firstName()).isNotBlank();
        assertThat(customer.lastName()).isNotBlank();
        assertThat(customer.gender()).isIn("M", "F");
        assertThat(customer.password())
                .hasSizeGreaterThanOrEqualTo(6)
                .matches(".*[A-Z].*")
                .matches(".*[0-9].*")
                .matches(".*[^A-Za-z0-9].*")
                .isEqualTo(customer.confirmPassword());
    }

    @Test(groups = "unit")
    public void emailsGoToTheReservedExampleDomainAndNeverRepeat() {
        Set<String> emails = new HashSet<>();
        for (int i = 0; i < 50; i++) {
            emails.add(CustomerFactory.valid().email());
        }

        assertThat(emails).hasSize(50).allMatch(email -> email.matches("[a-z0-9.]+@example\\.com"));
    }

    @Test(groups = "unit")
    public void mismatchedPasswordsDifferOnlyInTheConfirmation() {
        Customer customer = CustomerFactory.withMismatchedPasswords();

        assertThat(customer.confirmPassword()).isNotEqualTo(customer.password()).startsWith(customer.password());
    }

    @Test(groups = "unit")
    public void blankHasNoValues() {
        Customer customer = CustomerFactory.blank();

        assertThat(customer.firstName() + customer.lastName() + customer.email() + customer.password()).isEmpty();
    }
}
