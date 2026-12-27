package io.github.logeshlodi.hybrid.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

/** Framework test (no browser): settings come from system properties first, then the file. */
public class ConfigTest {

    @AfterMethod(alwaysRun = true)
    public void clear() {
        System.clearProperty("explicit.wait.seconds");
    }

    @Test(groups = "unit")
    public void readsTheBundledFile() {
        assertThat(Config.get("live.login.url")).startsWith("https://");
    }

    @Test(groups = "unit")
    public void aSystemPropertyWinsOverTheFile() {
        System.setProperty("explicit.wait.seconds", "3");

        assertThat(Config.getInt("explicit.wait.seconds", 10)).isEqualTo(3);
    }

    @Test(groups = "unit")
    public void aMissingKeyFallsBackToTheDefault() {
        assertThat(Config.get("no.such.key", "fallback")).isEqualTo("fallback");
        assertThat(Config.getBoolean("no.such.key", true)).isTrue();
    }
}
