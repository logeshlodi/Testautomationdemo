package io.github.logeshlodi.hybrid.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.net.URI;
import java.time.Duration;
import java.util.Map;

import org.testng.annotations.Test;

import io.github.logeshlodi.hybrid.config.Settings.Browser;
import io.github.logeshlodi.hybrid.config.Settings.Target;

/**
 * Framework test (no browser): typed settings, the target switch, and one message for every mistake.
 *
 * <p>The settings come from a map, not from system properties or environment variables, so the
 * test gives the same answer on a laptop and in the Grid CI job (which sets GRID_URL), and it never
 * changes a setting that the browser tests in the same run depend on.
 */
public class SettingsTest {

    private static Settings settings(Map<String, String> values) {
        return Settings.from(key -> values.getOrDefault(key, ""));
    }

    @Test(groups = "unit")
    public void nothingSetGivesTheDefaults() {
        Settings settings = settings(Map.of());

        assertThat(settings.browser()).isEqualTo(Browser.CHROME);
        assertThat(settings.target()).isEqualTo(Target.LOCAL);
        assertThat(settings.gridUrl()).isEmpty();
        assertThat(settings.explicitWait()).isEqualTo(Duration.ofSeconds(10));
    }

    @Test(groups = "unit")
    public void theSettingsOfThisRunAreValid() {
        // Whatever this run was started with (file, -D flags, environment) must pass the checks.
        assertThat(Settings.current()).isNotNull();
    }

    @Test(groups = "unit")
    public void valuesBecomeTypes() {
        Settings settings = settings(Map.of("browser", " Firefox ", "explicit.wait.seconds", "4"));

        assertThat(settings.browser()).isEqualTo(Browser.FIREFOX);
        assertThat(settings.browser().id()).isEqualTo("firefox");
        assertThat(settings.explicitWait()).isEqualTo(Duration.ofSeconds(4));
    }

    @Test(groups = "unit")
    public void aGridUrlAloneStillMeansGrid() {
        Settings settings = settings(Map.of("grid.url", "http://localhost:4444"));

        assertThat(settings.target()).isEqualTo(Target.GRID);
        assertThat(settings.gridUrl()).contains(URI.create("http://localhost:4444"));
    }

    @Test(groups = "unit")
    public void targetLocalIgnoresAGridUrl() {
        Settings settings = settings(Map.of("driver.target", "local", "grid.url", "http://localhost:4444"));

        assertThat(settings.gridUrl()).isEmpty();
    }

    @Test(groups = "unit")
    public void targetGridNeedsAGridUrl() {
        assertThatThrownBy(() -> settings(Map.of("driver.target", "grid")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("grid.url is needed");
    }

    @Test(groups = "unit")
    public void everyMistakeIsReportedAtOnce() {
        Map<String, String> typos = Map.of("browser", "chorme", "headless", "yes",
                "explicit.wait.seconds", "ten", "retry.max", "-1");

        assertThatThrownBy(() -> settings(typos))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("4 problem(s)")
                .hasMessageContaining("browser 'chorme' is unknown")
                .hasMessageContaining("headless 'yes' must be true or false")
                .hasMessageContaining("explicit.wait.seconds 'ten' is not a whole number")
                .hasMessageContaining("retry.max is -1");
    }

    @Test(groups = "unit")
    public void aGridUrlMustBeHttp() {
        assertThatThrownBy(() -> settings(Map.of("grid.url", "localhost:4444")))
                .hasMessageContaining("must be an http(s) URL");
    }
}
