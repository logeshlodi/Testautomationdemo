package io.github.logeshlodi.hybrid.tests.controls;

import static org.assertj.core.api.Assertions.assertThat;

import org.testng.annotations.Test;

import io.github.logeshlodi.hybrid.base.TestBase;
import io.github.logeshlodi.hybrid.dataproviders.ControlDataProviders;
import io.github.logeshlodi.hybrid.listeners.RetryAnalyzer;
import io.github.logeshlodi.hybrid.model.FormData;
import io.github.logeshlodi.hybrid.pages.controls.WebFormPage;
import io.github.logeshlodi.hybrid.practice.ControlUrls;

/**
 * Text box, password, text area, disabled and read-only fields, native dropdown, datalist, check
 * boxes, radio buttons, range slider, date field, submit button and a keyboard shortcut, on
 * Selenium's web form (www.selenium.dev/selenium/web/web-form.html).
 *
 * <p>The first test is data-driven from Excel (sheet "WebForm" of controls-data.xlsx): one run per row.
 */
public class FormControlsTest extends TestBase {

    private WebFormPage openForm() {
        return new WebFormPage(driver()).open(ControlUrls.seleniumWeb("web-form.html"));
    }

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class,
            dataProvider = "webForms", dataProviderClass = ControlDataProviders.class,
            description = "Every field of the web form, filled from one Excel row, is submitted")
    public void fillsAndSubmitsTheFormFromExcel(FormData data) {
        WebFormPage page = openForm().fill(data);

        assertThat(page.textValue()).isEqualTo(data.text());
        assertThat(page.textareaValue()).isEqualTo(data.textarea());
        assertThat(page.selectedOption()).isEqualTo(data.dropdown());
        assertThat(page.isCheckbox2Checked()).isEqualTo("Y".equalsIgnoreCase(data.checkbox()));
        assertThat(page.isRadio2Selected()).isEqualTo("2".equals(data.radio()));
        assertThat(page.sliderValue()).isEqualTo(data.slider());
        assertThat(page.submit()).isEqualTo("Received!");
    }

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class,
            description = "A disabled field cannot be used, a read-only field keeps its value")
    public void disabledAndReadonlyFields() {
        WebFormPage page = openForm();

        assertThat(page.isDisabledFieldEnabled()).isFalse();
        assertThat(page.readonlyAttribute()).isNotNull();
    }

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class,
            description = "Check boxes are independent, radio buttons of one group are not")
    public void checkboxesAndRadioButtons() {
        WebFormPage page = openForm();
        assertThat(page.isCheckbox1Checked()).as("checked by default").isTrue();
        assertThat(page.isRadio1Selected()).as("selected by default").isTrue();

        page.fill(new FormData("x", "x", "x", "One", "x", "Y", "2", "5", "01/01/2030"));

        assertThat(page.isCheckbox1Checked() && page.isCheckbox2Checked()).as("both check boxes ticked").isTrue();
        assertThat(page.isRadio2Selected()).isTrue();
        assertThat(page.isRadio1Selected()).as("choosing radio 2 unselects radio 1").isFalse();
    }

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class,
            description = "A native dropdown: pick by visible text, by value and by index")
    public void nativeDropdownThreeWays() {
        WebFormPage page = openForm();
        assertThat(page.dropdownOptions()).containsExactly("Open this select menu", "One", "Two", "Three");

        assertThat(page.selectByValue("3").selectedOption()).isEqualTo("Three");
        assertThat(page.selectByIndex(1).selectedOption()).isEqualTo("One");
    }

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class,
            description = "Keyboard shortcut: Ctrl+A then Delete empties a text box")
    public void keyboardShortcutClearsTheText() {
        WebFormPage page = openForm().typeText("text to remove");

        assertThat(page.clearTextWithShortcut().textValue()).isEmpty();
    }

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class,
            description = "A range slider moved with the keyboard")
    public void rangeSliderWithKeys() {
        WebFormPage page = openForm();
        assertThat(page.sliderValue()).as("starts in the middle").isEqualTo("5");

        assertThat(page.setSlider(9).sliderValue()).isEqualTo("9");
    }
}
