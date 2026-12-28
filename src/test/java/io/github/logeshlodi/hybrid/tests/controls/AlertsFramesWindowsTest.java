package io.github.logeshlodi.hybrid.tests.controls;

import static org.assertj.core.api.Assertions.assertThat;

import org.testng.annotations.Test;

import io.github.logeshlodi.hybrid.base.TestBase;
import io.github.logeshlodi.hybrid.listeners.RetryAnalyzer;
import io.github.logeshlodi.hybrid.pages.controls.AlertsPage;
import io.github.logeshlodi.hybrid.pages.controls.FramesPage;
import io.github.logeshlodi.hybrid.pages.controls.IframeFormPage;
import io.github.logeshlodi.hybrid.pages.controls.WindowsPage;
import io.github.logeshlodi.hybrid.practice.ControlUrls;

/**
 * The things the driver must switch to: JavaScript alerts, confirms and prompts, nested frames, a
 * form inside an iframe, new windows and tabs (the-internet and Selenium's iframes.html).
 */
public class AlertsFramesWindowsTest extends TestBase {

    private AlertsPage alerts() {
        return new AlertsPage(driver()).open(ControlUrls.theInternet("javascript_alerts"));
    }

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class, description = "A JavaScript alert")
    public void alert() {
        AlertsPage page = alerts();

        assertThat(page.acceptAlert()).isEqualTo("I am a JS Alert");
        assertThat(page.result()).isEqualTo("You successfully clicked an alert");
    }

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class, description = "A confirm: OK and Cancel")
    public void confirm() {
        AlertsPage page = alerts();

        assertThat(page.confirm(true).result()).isEqualTo("You clicked: Ok");
        assertThat(page.confirm(false).result()).isEqualTo("You clicked: Cancel");
    }

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class, description = "A prompt: type an answer")
    public void prompt() {
        assertThat(alerts().answerPrompt("Hybrid framework").result()).isEqualTo("You entered: Hybrid framework");
    }

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class, description = "Nested frames, in and out")
    public void nestedFrames() {
        FramesPage page = new FramesPage(driver()).open(ControlUrls.theInternet("nested_frames"));

        assertThat(page.textOfTopFrame("frame-left")).isEqualTo("LEFT");
        assertThat(page.textOfTopFrame("frame-middle")).isEqualTo("MIDDLE");
        assertThat(page.textOfTopFrame("frame-right")).isEqualTo("RIGHT");
        assertThat(page.textOfBottomFrame()).isEqualTo("BOTTOM");
    }

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class, description = "A form inside an iframe")
    public void formInsideAnIframe() {
        IframeFormPage page = new IframeFormPage(driver()).open(ControlUrls.seleniumWeb("iframes.html"))
                .submitFormInFrame("learner@example.com", "30");

        assertThat(page.currentDocumentAddress()).contains("resultPage.html");
        assertThat(page.leaveFrameAndReadHeading()).isEqualTo("This is the heading");
    }

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class, description = "A link that opens a new window")
    public void newWindow() {
        WindowsPage page = new WindowsPage(driver()).open(ControlUrls.theInternet("windows"));

        assertThat(page.openNewWindowAndReadHeading()).isEqualTo("New Window");
        assertThat(page.windowCount()).as("the new window was closed").isEqualTo(1);
    }

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class, description = "A new tab opened by Selenium 4")
    public void newTab() {
        WindowsPage page = new WindowsPage(driver()).open(ControlUrls.theInternet("windows"));

        assertThat(page.openInNewTab(ControlUrls.seleniumWeb("web-form.html"))).isEqualTo("Web form");
        assertThat(page.windowCount()).isEqualTo(2);
    }
}
