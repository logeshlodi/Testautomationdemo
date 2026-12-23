package com.qa.testcase;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;

import org.openqa.selenium.TimeoutException;
import org.testng.SkipException;
import org.testng.annotations.Test;

import com.qa.base.TestBase;
import com.qa.config.Config;
import com.qa.listeners.RetryAnalyzer;
import com.qa.pages.LoginPage;
import com.qa.practice.AppUrls;

/**
 * The same flow on the real, public nopCommerce admin demo (group "live": {@code ./mvnw verify -Plive}).
 *
 * <p>Why a separate group: a public demo can be slow, change its pages or put a bot check in
 * front of automated browsers. Keeping these tests apart means the everyday build never fails
 * for a reason outside the project. CI runs them in their own job that cannot block a merge.
 *
 * <p>Two more real-world lessons:
 * <ul>
 *   <li>When the site answers with a "verify you are human" page instead of the login form,
 *       the test is <em>skipped</em> with that reason, not failed and not worked around. A
 *       skip says "not tested today"; a failure would wrongly say "the login is broken".</li>
 *   <li>A public site is the one place where a retry is fair, so these tests use RetryAnalyzer.</li>
 * </ul>
 * The title is "nopCommerce demo store. Login" today (it was "Your store. Login" in 2021),
 * so the test checks the stable part.
 */
public class LiveLoginPageTest extends TestBase {

    @Test(groups = "live", retryAnalyzer = RetryAnalyzer.class, description = "The live demo login page loads")
    public void liveLoginPageLoads() {
        String title = openLiveLoginPage().validateLoginPageTitle();

        assertThat(title).endsWith("Login");
    }

    @Test(groups = "live", retryAnalyzer = RetryAnalyzer.class,
            description = "The published demo admin login opens the live dashboard")
    public void liveAdminLoginOpensTheDashboard() {
        LoginPage page = openLiveLoginPage();

        String title = page.login(Config.get("app.username"), Config.get("app.password")).getTitle();

        assertThat(title).contains("Dashboard");
    }

    private LoginPage openLiveLoginPage() {
        LoginPage page = new LoginPage(driver());
        try {
            return page.open(AppUrls.liveLogin());
        } catch (TimeoutException e) {
            String title = driver().getTitle();
            String source = driver().getPageSource().toLowerCase(Locale.ROOT);
            if (title.toLowerCase(Locale.ROOT).contains("just a moment") || source.contains("challenge-platform")
                    || source.contains("verify you are human")) {
                throw new SkipException("The live demo showed a bot check instead of the login form (page title: '"
                        + title + "'). Not tested today.");
            }
            throw e;
        }
    }
}
