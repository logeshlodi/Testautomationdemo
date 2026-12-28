package io.github.logeshlodi.hybrid.practice;

import io.github.logeshlodi.hybrid.config.Config;

/**
 * Where the controls tests ({@code io.github.logeshlodi.hybrid.tests.controls}) find their pages.
 *
 * <p>Dec 2026: added so the framework has one working example of every common web control
 * (inputs, dropdowns, alerts, frames, windows, shadow DOM, drag and drop, files, tables, waits,
 * cookies...). The login and register pages of the project have no such controls, so these
 * examples use well-known public practice sites, each picked because it has a page made for
 * that control:
 * <ul>
 *   <li>the-internet.herokuapp.com (Sauce Labs' practice app),</li>
 *   <li>www.selenium.dev/selenium/web (the pages Selenium's own tests use),</li>
 *   <li>jqueryui.com/resources/demos (jQuery UI's widget demos, without the iframe of the main site),</li>
 *   <li>letcode.in (a paginated, sortable table) and testpages.eviltester.com (mouse events).</li>
 * </ul>
 * There is no local copy of these pages, so the tests are in TestNG group "live" only and run
 * with {@code ./mvnw verify -Plive} (CI: the "live" job). Each base address is a setting, so a
 * mirror can be used without a code change.
 */
public final class ControlUrls {

    private ControlUrls() {
    }

    /** A page of the-internet, e.g. {@code theInternet("javascript_alerts")}. */
    public static String theInternet(String path) {
        return join(Config.get("live.theInternet.url", "https://the-internet.herokuapp.com"), path);
    }

    /** A page of Selenium's own test site, e.g. {@code seleniumWeb("web-form.html")}. */
    public static String seleniumWeb(String path) {
        return join(Config.get("live.seleniumWeb.url", "https://www.selenium.dev/selenium/web"), path);
    }

    /** A jQuery UI demo page, e.g. {@code jqueryUi("datepicker/default.html")}. */
    public static String jqueryUi(String path) {
        return join(Config.get("live.jqueryUiDemos.url", "https://jqueryui.com/resources/demos"), path);
    }

    /** A LetCode practice page, e.g. {@code letcode("advancedtable")}. */
    public static String letcode(String path) {
        return join(Config.get("live.letcode.url", "https://letcode.in"), path);
    }

    /** A page of Alan Richardson's Test Pages, e.g. {@code testPages("pages/interaction/javascript-events/")}. */
    public static String testPages(String path) {
        return join(Config.get("live.testPages.url", "https://testpages.eviltester.com"), path);
    }

    /** The same address with a user name and password in it, for HTTP basic authentication. */
    public static String withLogin(String url, String user, String password) {
        return url.replaceFirst("^(https?://)", "$1" + user + ":" + password + "@");
    }

    private static String join(String base, String path) {
        return base.replaceAll("/+$", "") + "/" + path.replaceAll("^/+", "");
    }
}
