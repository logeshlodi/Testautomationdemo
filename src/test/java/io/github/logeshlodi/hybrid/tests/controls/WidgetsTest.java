package io.github.logeshlodi.hybrid.tests.controls;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import org.testng.annotations.Test;

import io.github.logeshlodi.hybrid.base.TestBase;
import io.github.logeshlodi.hybrid.listeners.RetryAnalyzer;
import io.github.logeshlodi.hybrid.pages.controls.DatePickerPage;
import io.github.logeshlodi.hybrid.pages.controls.EntryAdPage;
import io.github.logeshlodi.hybrid.pages.controls.ModalDialogPage;
import io.github.logeshlodi.hybrid.pages.controls.NotificationMessagePage;
import io.github.logeshlodi.hybrid.pages.controls.ShadowDomPage;
import io.github.logeshlodi.hybrid.pages.controls.TooltipPage;
import io.github.logeshlodi.hybrid.practice.ControlUrls;

/** Date picker, tooltip, modal dialogs, shadow DOM and an in-page notification (jQuery UI, the-internet). */
public class WidgetsTest extends TestBase {

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class, description = "Pick a date two months ahead in a calendar")
    public void datePicker() {
        LocalDate date = LocalDate.now().plusMonths(2).withDayOfMonth(15);
        DatePickerPage page = new DatePickerPage(driver()).open(ControlUrls.jqueryUi("datepicker/default.html"));

        assertThat(page.pick(date).value()).isEqualTo(date.format(DateTimeFormatter.ofPattern("MM/dd/yyyy")));
    }

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class, description = "A tooltip shown on hover")
    public void tooltip() {
        String tooltip = new TooltipPage(driver()).open(ControlUrls.jqueryUi("tooltip/default.html")).hoverAgeAndReadTooltip();

        assertThat(tooltip).isEqualTo("We ask for your age only for statistical purposes.");
    }

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class, description = "A modal confirmation dialog")
    public void modalDialog() {
        ModalDialogPage page = new ModalDialogPage(driver()).open(ControlUrls.jqueryUi("dialog/modal-confirmation.html"));
        assertThat(page.title()).isEqualTo("Empty the recycle bin?");
        assertThat(page.overlayIsShown()).isTrue();

        assertThat(page.press("Cancel").isOpen()).isFalse();
    }

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class, description = "A pop-up modal that appears after the page loads")
    public void entryAdModal() {
        EntryAdPage page = new EntryAdPage(driver()).open(ControlUrls.theInternet("entry_ad"));

        assertThat(page.waitForModalTitle()).isEqualToIgnoringCase("This is a modal window");
        assertThat(page.closeModal().modalIsShown()).isFalse();
    }

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class, description = "Search inside a shadow root")
    public void shadowDom() {
        ShadowDomPage page = new ShadowDomPage(driver()).open(ControlUrls.theInternet("shadowdom"));

        assertThat(page.slotIsVisibleToNormalLocators()).isFalse();
        assertThat(page.slotNameInsideShadowRoot()).isEqualTo("my-text");
        assertThat(page.slottedText()).isEqualTo("Let's have some different text!");
    }

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class, description = "A notification whose text is one of several")
    public void notificationMessage() {
        String message = new NotificationMessagePage(driver()).open(ControlUrls.theInternet("notification_message_rendered"))
                .clickAndReadMessage();

        assertThat(message).startsWith("Action");
    }
}
