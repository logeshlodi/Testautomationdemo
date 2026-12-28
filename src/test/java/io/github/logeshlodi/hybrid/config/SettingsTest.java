package io.github.logeshlodi.hybrid.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.net.URI;
import java.time.Duration;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import io.github.logeshlodi.hybrid.config.Settings.Browser;
import io.github.logeshlodi.hybrid.config.Settings.Target;

/** Framework test (no browser): typed settings, the target switch, and one message for every mistake. */
public class SettingsTest {

    private static final String[] KEYS = {"browser", "headless", "driver.target", "grid.url", "explicit.wait.seconds", "retry.max"};

    @AfterMethod(alwaysRun = true)
    public void clear() {
        for (String key : KEYS) {
            System.clearProperty(key);
        }
    }

    @Test(groups = "unit")
    public void theBundledDefaultsAreValid() {
        Settings settings = Settings.current();

        assertThat(settings.target()).isEqualTo(Target.LOCAL);
        assertThat(settings.gridUrl()).isEmpty();
        assertThat(settings.explicitWait()).isEqualTo(Duration.ofSeconds(10));
    }

    @Test(groups = "unit")
    public void valuesBecomeTypes() {
        System.setProperty("browser", " Firefox ");
        System.setProperty("explicit.wait.seconds", "4");

        Settings settings = Settings.current();

        assertThat(settings.browser()).isEqualTo(Browser.FIREFOX);
        assertThat(settings.browser().id()).isEqualTo("firefox");
        assertThat(settings.explicitWait()).isEqualTo(Duration.ofSeconds(4));
    }

    @Test(groups = "unit")
    public void aGridUrlAloneStillMeansGrid() {
        System.setProperty("grid.url", "http://localhost:4444");

        Settings settings = Settings.current();

        assertThat(settings.target()).isEqualTo(Target.GRID);
        assertThat(settings.gridUrl()).contains(URI.create("http://localhost:4444"));
    }

    @Test(groups = "unit")
    public void targetLocalIgnoresAGridUrl() {
        System.setProperty("driver.target", "local");
        System.setProperty("grid.url", "http://localhost:4444");

        assertThat(Settings.current().gridUrl()).isEmpty();
    }

    @Test(groups = "unit")
    public void targetGridNeedsAGridUrl() {
        System.setProperty("driver.target", "grid");

        assertThatThrownBy(Settings::current)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("grid.url is needed");
    }

    @Test(groups = "unit")
    public void everyMistakeIsReportedAtOnce() {
        System.setProperty("browser", "chorme");
        System.setProperty("headless", "yes");
        System.setProperty("explicit.wait.seconds", "ten");
        System.setProperty("retry.max", "-1");

        assertThatThrownBy(Settings::current)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("4 problem(s)")
                .hasMessageContaining("browser 'chorme' is unknown")
                .hasMessageContaining("headless 'yes' must be true or false")
                .hasMessageContaining("explicit.wait.seconds 'ten' is not a whole number")
                .hasMessageContaining("retry.max is -1");
    }

    @Test(groups = "unit")
    public void aGridUrlMustBeHttp() {
        System.setProperty("grid.url", "localhost:4444");

        assertThatThrownBy(Settings::current).hasMessageContaining("must be an http(s) URL");
    }
}
