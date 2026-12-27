package io.github.logeshlodi.hybrid.practice;

import java.util.Locale;

import io.github.logeshlodi.hybrid.config.Config;

/**
 * Where the tests find the application under test.
 *
 * <p>Two copies of every page the tests use:
 * <ul>
 *   <li><b>live</b> ({@code site=live}, set by {@code ./mvnw verify -Plive}): the public practice
 *       sites, the OrangeHRM demo for the admin login and dashboard ({@code live.login.url}) and the
 *       Tricentis Demo Web Shop for the register form ({@code live.register.url}).</li>
 *   <li><b>local</b> (the default): copies of those pages served from inside the test run, so the
 *       everyday build passes offline and is never broken by a site outside the project.</li>
 * </ul>
 *
 * <p>Dec 2026: the live address used to be the nopCommerce admin demo, which now shows every CI
 * browser a Cloudflare check, so no test had really run on a live site. The tests now open the
 * page through {@link #login()} and {@link #register()}, which pick the copy, so one test runs on
 * both; before, only {@code LiveLoginPageTest} could reach the live site.
 */
public final class AppUrls {

    private AppUrls() {
    }

    /** True when the run should use the public sites ({@code -Dsite=live}, {@code SITE=live} or {@code -Plive}). */
    public static boolean live() {
        return "live".equals(Config.get("site", "local").toLowerCase(Locale.ROOT));
    }

    /** The admin login page of the current site (live or local). */
    public static String login() {
        return live() ? liveLogin() : localLogin();
    }

    /** The store's register page of the current site (live or local). */
    public static String register() {
        return live() ? liveRegister() : localRegister();
    }

    public static String localLogin() {
        return PracticeSite.url("admin/login.html");
    }

    public static String localRegister() {
        return PracticeSite.url("store/register.html");
    }

    public static String liveLogin() {
        return Config.get("live.login.url", "https://opensource-demo.orangehrmlive.com/web/index.php/auth/login");
    }

    public static String liveRegister() {
        return Config.get("live.register.url", "https://demowebshop.tricentis.com/register");
    }
}
