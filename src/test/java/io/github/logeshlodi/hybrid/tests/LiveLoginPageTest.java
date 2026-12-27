package io.github.logeshlodi.hybrid.tests;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;

import org.openqa.selenium.TimeoutException;
import org.testng.SkipException;
import org.testng.annotations.Test;

import io.github.logeshlodi.hybrid.base.TestBase;
import io.github.logeshlodi.hybrid.config.Config;
import io.github.logeshlodi.hybrid.listeners.RetryAnalyzer;
import io.github.logeshlodi.hybrid.pages.LoginPage;
import io.github.logeshlodi.hybrid.practice.AppUrls;

/**
 * Tests that only make sense on the real, public site (group "live": {@code ./mvnw verify -Plive}).
 *
 * <p>Why a separate group: a public demo can be slow, change its pages or put a bot check in
 * front of automated browsers. Keeping these tests apart means the everyday build never fails
 * for a reason outside the project. CI runs the live group in its own job that cannot block a merge.
 *
 * <p>Three more real-world lessons:
 * <ul>
 *   <li>The login comes from configuration ({@code app.username}, {@code app.password}), not from
 *       Excel: in a real project they are passed in from a CI secret.</li>
 *   <li>When the site answers with a "verify you are human" page instead of the login form,
 *       the test is <em>skipped</em> with that reason, not failed and not worked around. A
 *       skip says "not tested today"; a failure would wrongly say "the login is broken". The CI
 *       live job then flags the skip, so "not tested" is never mistaken for "passed".</li>
 *   <li>A public site is the one place where a retry is fair, so these tests use RetryAnalyzer.</li>
 * </ul>
 *
 * <p>Dec 2026: this class used the nopCommerce admin demo, which showed every CI browser a Cloudflare
 * "Just a moment..." page, so both tests were skipped on every run and nothing was really tested.
 * It now uses the OrangeHRM open-source demo and the login that its login page prints.
 */
public class LiveLoginPageTest extends TestBase {

    @Test(groups = "live", retryAnalyzer = RetryAnalyzer.class, description = "The live demo login page loads")
    public void liveLoginPageLoads() {
        String title = openLiveLoginPage().validateLoginPageTitle();

        assertThat(title).isEqualTo("OrangeHRM");
    }

    @Test(groups = "live", retryAnalyzer = RetryAnalyzer.class,
            description = "The published demo admin login opens the live dashboard")
    public void liveAdminLoginOpensTheDashboard() {
        LoginPage page = openLiveLoginPage();

        String header = page.login(Config.get("app.username"), Config.get("app.password")).headerText();

        assertThat(header).isEqualTo("Dashboard");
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
