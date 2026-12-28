package io.github.logeshlodi.hybrid.tests.controls;

import static org.assertj.core.api.Assertions.assertThat;

import org.testng.annotations.Test;

import io.github.logeshlodi.hybrid.base.TestBase;
import io.github.logeshlodi.hybrid.dataproviders.ControlDataProviders;
import io.github.logeshlodi.hybrid.listeners.RetryAnalyzer;
import io.github.logeshlodi.hybrid.pages.controls.AutocompletePage;
import io.github.logeshlodi.hybrid.pages.controls.MultiSelectPage;
import io.github.logeshlodi.hybrid.pages.controls.SelectMenuPage;
import io.github.logeshlodi.hybrid.practice.ControlUrls;

/**
 * Dropdowns beyond the single native one: a multi-select (Selenium's formPage.html), a custom
 * dropdown and an autocomplete (jQuery UI demos), plus a text area that already holds text.
 * The native single dropdown is in {@link FormControlsTest}.
 */
public class DropdownsTest extends TestBase {

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class,
            description = "A multi-select: select, deselect, deselect all")
    public void multiSelect() {
        MultiSelectPage page = new MultiSelectPage(driver()).open(ControlUrls.seleniumWeb("formPage.html"));
        assertThat(page.isMultiple()).isTrue();
        assertThat(page.selected()).containsExactly("Eggs", "Sausages");

        assertThat(page.select("Ham").deselect("Eggs").selected()).containsExactly("Ham", "Sausages");
        assertThat(page.deselectAll().selected()).isEmpty();
    }

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class,
            description = "A text area that already holds text is cleared and typed again")
    public void textareaWithText() {
        MultiSelectPage page = new MultiSelectPage(driver()).open(ControlUrls.seleniumWeb("formPage.html"));

        assertThat(page.replaceTextareaText("Line one\nLine two")).isEqualTo("Line one\nLine two");
    }

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class,
            description = "A custom dropdown built from spans and list items")
    public void customDropdown() {
        SelectMenuPage page = new SelectMenuPage(driver()).open(ControlUrls.jqueryUi("selectmenu/default.html"));
        assertThat(page.selectedSpeed()).isEqualTo("Medium");

        page.chooseSpeed("Fast");

        assertThat(page.selectedSpeed()).isEqualTo("Fast");
        assertThat(page.hiddenSelectValue()).isEqualTo("Fast");
    }

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class,
            dataProvider = "autocomplete", dataProviderClass = ControlDataProviders.class,
            description = "An autocomplete box: type, wait for suggestions, pick one (Excel rows)")
    public void autocomplete(String letters, String pick) {
        AutocompletePage page = new AutocompletePage(driver()).open(ControlUrls.jqueryUi("autocomplete/default.html"));

        assertThat(page.typeAndReadSuggestions(letters)).contains(pick);
        assertThat(page.pick(pick).value()).isEqualTo(pick);
    }
}
