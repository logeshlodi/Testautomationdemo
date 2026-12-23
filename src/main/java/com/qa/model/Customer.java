package com.qa.model;

import java.util.Objects;

/**
 * Data for the signup form, built with the Builder pattern.
 *
 * <p>Why a builder: the form has many fields and most tests care about one or two. A builder
 * starts from sensible defaults, so a test only states what matters to it:
 * {@code Customer.builder().email("new@example.com").build()}. A constructor with eight
 * strings would be easy to call with two values swapped.
 *
 * @param gender "M", "F" or "" (not given)
 */
public record Customer(String gender, String firstName, String lastName, String email,
                       String company, boolean newsletter, String password, String confirmPassword) {

    public Customer {
        Objects.requireNonNull(email, "email");
    }

    public static Builder builder() {
        return new Builder();
    }

    /** Fluent builder with defaults that pass the form's validation. */
    public static final class Builder {
        private String gender = "M";
        private String firstName = "Test";
        private String lastName = "User";
        private String email = "test.user@example.com";
        private String company = "";
        private boolean newsletter;
        private String password = "Secret#2026";
        private String confirmPassword;

        private Builder() {
        }

        public Builder gender(String value) {
            this.gender = value;
            return this;
        }

        public Builder firstName(String value) {
            this.firstName = value;
            return this;
        }

        public Builder lastName(String value) {
            this.lastName = value;
            return this;
        }

        public Builder email(String value) {
            this.email = value;
            return this;
        }

        public Builder company(String value) {
            this.company = value;
            return this;
        }

        public Builder newsletter(boolean value) {
            this.newsletter = value;
            return this;
        }

        public Builder password(String value) {
            this.password = value;
            return this;
        }

        /** Leave unset to repeat the password. */
        public Builder confirmPassword(String value) {
            this.confirmPassword = value;
            return this;
        }

        public Customer build() {
            return new Customer(gender, firstName, lastName, email, company, newsletter, password,
                    confirmPassword == null ? password : confirmPassword);
        }
    }
}
