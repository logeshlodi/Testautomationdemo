package com.qa.testcase;

import static org.assertj.core.api.Assertions.assertThat;

import org.testng.annotations.Test;

import com.qa.base.TestBase;
import com.qa.config.Config;
import com.qa.pages.LoginPage;
import com.qa.practice.AppUrls;

/**
 * The same flow on the real, public nopCommerce admin demo (group "live": {@code ./mvnw verify -Plive}).
 *
 * <p>Why a separate group: a public demo can be slow, change its pages or put a bot check in
 * front of automated browsers. Keeping these tests apart means the everyday build never fails
 * for a reason outside the project. CI runs them in their own job that cannot block a merge.
 * The title is "nopCommerce demo store. Login" today (it was "Your store. Login" in 2021), so the
 * test checks the stable part.
 */
public class LiveLoginPageTest extends TestBase {

    @Test(groups = "live", description = "The live demo login page loads")
    public void liveLoginPageLoads() {
        String title = new LoginPage(driver()).open(AppUrls.liveLogin()).validateLoginPageTitle();

        assertThat(title).endsWith("Login");
    }

    @Test(groups = "live", description = "The published demo admin login opens the live dashboard")
    public void liveAdminLoginOpensTheDashboard() {
        LoginPage page = new LoginPage(driver()).open(AppUrls.liveLogin());

        String title = page.login(Config.get("app.username"), Config.get("app.password")).getTitle();

        assertThat(title).contains("Dashboard");
    }
}
