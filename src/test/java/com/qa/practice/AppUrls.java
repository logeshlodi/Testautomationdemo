package com.qa.practice;

import com.qa.config.Config;

/**
 * Where the tests find the application under test.
 *
 * <p>Browser tests in the "local" group use the practice site served from inside the test run,
 * so they pass offline and in CI. Tests in the "live" group use the public nopCommerce
 * admin demo from {@code live.url} (run them with {@code ./mvnw verify -Plive}).
 */
public final class AppUrls {

    private AppUrls() {
    }

    public static String localLogin() {
        return PracticeSite.url("admin/login.html");
    }

    public static String localRegister() {
        return PracticeSite.url("store/register.html");
    }

    public static String liveLogin() {
        return Config.get("live.url", "https://admin-demo.nopcommerce.com/login");
    }
}
