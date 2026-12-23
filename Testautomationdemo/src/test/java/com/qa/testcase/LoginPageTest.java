package com.qa.testcase;

import static org.assertj.core.api.Assertions.assertThat;

import org.testng.annotations.Test;

import com.qa.base.TestBase;
import com.qa.dataproviders.DataReader;
import com.qa.pages.HomePage;
import com.qa.pages.LoginPage;
import com.qa.practice.AppUrls;

/**
 * The original two tests (title, data-driven login), now runnable anywhere, plus a negative test.
 *
 * <p>What changed and why:
 * <ul>
 *   <li>They run against the practice copy of the nopCommerce admin login (group "local"), so they
 *       pass offline and in CI. {@link LiveLoginPageTest} runs the same flow on the real demo.</li>
 *   <li>{@code priority} was used to order the tests. Tests should not depend on each other, and
 *       each one now starts its own browser, so the order no longer matters.</li>
 *   <li>The test no longer extends the page's parent or reads {@code driver} from a static field;
 *       pages get the driver through their constructor.</li>
 *   <li>AssertJ replaces org.testng.Assert (deprecated in TestNG 7.13) and puts the value first:
 *       the old {@code assertEquals("NopCommerce News", actual)} had the arguments swapped.</li>
 * </ul>
 */
public class LoginPageTest extends TestBase {

    private LoginPage openLoginPage() {
        return new LoginPage(driver()).open(AppUrls.localLogin());
    }

    @Test(groups = {"local", "smoke"}, description = "The login page shows the store title")
    public void loginPageHasTheStoreTitle() {
        String title = openLoginPage().validateLoginPageTitle();

        assertThat(title).isEqualTo("Your store. Login");
    }

    @Test(groups = {"local", "smoke"}, dataProvider = "validLogins", dataProviderClass = DataReader.class,
            description = "A valid admin login from Excel opens the dashboard")
    public void validLoginOpensTheDashboard(String username, String password) {
        HomePage home = openLoginPage().login(username, password);

        assertThat(home.newsCardTitle()).isEqualTo("NopCommerce News");
    }

    @Test(groups = {"local", "regression"}, dataProvider = "invalidLogins", dataProviderClass = DataReader.class,
            description = "A wrong login from Excel shows the expected error")
    public void invalidLoginShowsAnError(String username, String password, String expectedError) {
        LoginPage page = openLoginPage().loginExpectingError(username, password);

        assertThat(page.errorMessage()).contains(expectedError);
    }
}
