package io.github.logeshlodi.hybrid.tests.controls;

import static org.assertj.core.api.Assertions.assertThat;

import org.testng.annotations.Test;

import io.github.logeshlodi.hybrid.base.TestBase;
import io.github.logeshlodi.hybrid.listeners.RetryAnalyzer;
import io.github.logeshlodi.hybrid.pages.controls.DynamicPage;
import io.github.logeshlodi.hybrid.practice.ControlUrls;

/** Explicit waits for content that loads late, disappears or becomes enabled (the-internet). */
public class WaitsTest extends TestBase {

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class, description = "A hidden element shown after loading")
    public void hiddenElementShownAfterLoading() {
        String text = new DynamicPage(driver()).open(ControlUrls.theInternet("dynamic_loading/1")).startAndWaitForText();

        assertThat(text).isEqualTo("Hello World!");
    }

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class, description = "An element added to the page after loading")
    public void elementAddedAfterLoading() {
        String text = new DynamicPage(driver()).open(ControlUrls.theInternet("dynamic_loading/2")).startAndWaitForText();

        assertThat(text).isEqualTo("Hello World!");
    }

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class, description = "Wait until an element disappears")
    public void disappearingElement() {
        String message = new DynamicPage(driver()).open(ControlUrls.theInternet("dynamic_controls")).removeCheckboxAndWait();

        assertThat(message).isEqualTo("It's gone!");
    }

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class, description = "Wait until a field is enabled")
    public void fieldEnabledLater() {
        DynamicPage page = new DynamicPage(driver()).open(ControlUrls.theInternet("dynamic_controls")).enableInputAndType("ready");

        assertThat(page.inputMessage()).isEqualTo("It's enabled!");
        assertThat(page.inputValue()).isEqualTo("ready");
    }
}
