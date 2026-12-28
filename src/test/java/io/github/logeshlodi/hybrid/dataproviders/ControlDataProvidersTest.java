package io.github.logeshlodi.hybrid.dataproviders;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.testng.annotations.Test;

import io.github.logeshlodi.hybrid.model.FormData;

/**
 * Framework test (no browser) for controls-data.xlsx: every sheet the controls examples read is
 * there with its columns, so a typo in the workbook fails here in seconds, not in the live run.
 * Dec 2026: added with the controls examples.
 */
public class ControlDataProvidersTest {

    private static List<Object[]> all(Iterator<Object[]> rows) {
        List<Object[]> list = new ArrayList<>();
        rows.forEachRemaining(list::add);
        return list;
    }

    @Test(groups = "unit")
    public void webFormRowsBecomeFormData() {
        List<Object[]> rows = all(ControlDataProviders.webForms());

        assertThat(rows).hasSizeGreaterThanOrEqualTo(2);
        FormData first = (FormData) rows.get(0)[0];
        assertThat(first.dropdown()).isIn("One", "Two", "Three");
        assertThat(Integer.parseInt(first.slider())).isBetween(0, 10);
        assertThat(first.radio()).isIn("1", "2");
    }

    @Test(groups = "unit")
    public void autocompleteRowsHaveLettersAndAPick() {
        assertThat(all(ControlDataProviders.autocomplete()))
                .isNotEmpty()
                .allSatisfy(row -> assertThat(((String) row[1]).toLowerCase()).startsWith(((String) row[0]).toLowerCase()));
    }

    @Test(groups = "unit")
    public void secureLoginRowsHaveThreeColumns() {
        assertThat(all(ControlDataProviders.secureLogins()))
                .hasSize(3)
                .allSatisfy(row -> assertThat(row).hasSize(3).doesNotContainNull());
    }
}
