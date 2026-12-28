package io.github.logeshlodi.hybrid.tests;

import static org.assertj.core.api.Assertions.assertThat;

import org.testng.annotations.Test;

import io.github.logeshlodi.hybrid.base.TestBase;
import io.github.logeshlodi.hybrid.dataproviders.LoginDataProviders;
import io.github.logeshlodi.hybrid.pages.HomePage;
import io.github.logeshlodi.hybrid.pages.LoginPage;
import io.github.logeshlodi.hybrid.practice.AppUrls;

/**
 * The original two tests (title, data-driven login), now runnable anywhere, plus a negative test.
 *
 * <p>What changed and why:
 * <ul>
 *   <li>They run in both groups: "local" opens the practice copy of the admin login, so they pass
 *       offline and in the everyday build; "live" ({@code ./mvnw verify -Plive}) opens the real
 *       OrangeHRM demo. {@link AppUrls#login()} picks the copy.</li>
 *   <li>Dec 2026: the flow moved from the nopCommerce admin demo, which shows CI browsers a
 *       Cloudflare check, to the OrangeHRM demo. The title is "OrangeHRM", the dashboard card is
 *       "Quick Launch" and the Excel rows hold OrangeHRM's published demo login and its messages.</li>
 *   <li>{@code priority} is kept from the old version (title first, then login) to show how
 *       TestNG orders the methods of a class: lower numbers run first, and a method without a
 *       priority counts as 0. It only sets the order. Each test still starts its own browser and
 *       does not need the one before it, so any test can also run alone.</li>
 *   <li>The test no longer extends the page's parent or reads {@code driver} from a static field;
 *       pages get the driver through their constructor.</li>
 *   <li>AssertJ replaces org.testng.Assert (deprecated in TestNG 7.13) and puts the value first:
 *       the old {@code assertEquals("NopCommerce News", actual)} had the arguments swapped.</li>
 * </ul>
 */
public class LoginPageTest extends TestBase {

    private LoginPage openLoginPage() {
        return new LoginPage(driver()).open(AppUrls.login());
    }

    @Test(priority = 1, groups = {"local", "live", "smoke"}, description = "The login page shows the product title")
    public void loginPageHasTheStoreTitle() {
        String title = openLoginPage().validateLoginPageTitle();

        assertThat(title).isEqualTo("OrangeHRM");
    }

    @Test(priority = 2, groups = {"local", "live", "smoke"}, dataProvider = "validLogins", dataProviderClass = LoginDataProviders.class,
            description = "A valid admin login from Excel opens the dashboard")
    public void validLoginOpensTheDashboard(String username, String password) {
        HomePage home = openLoginPage().login(username, password);

        assertThat(home.quickLaunchCardTitle()).isEqualTo("Quick Launch");
    }

    @Test(groups = {"local", "live", "regression"}, dataProvider = "invalidLogins", dataProviderClass = LoginDataProviders.class,
            description = "A wrong login from Excel shows the expected error")
    public void invalidLoginShowsAnError(String username, String password, String expectedError) {
        LoginPage page = openLoginPage().loginExpectingError(username, password);

        assertThat(page.errorMessage()).contains(expectedError);
    }
}
