package io.github.logeshlodi.hybrid.tests.controls;

import static org.assertj.core.api.Assertions.assertThat;

import java.text.Collator;
import java.util.List;
import java.util.Locale;

import org.testng.annotations.Test;

import io.github.logeshlodi.hybrid.base.TestBase;
import io.github.logeshlodi.hybrid.listeners.RetryAnalyzer;
import io.github.logeshlodi.hybrid.pages.controls.PaginatedTablePage;
import io.github.logeshlodi.hybrid.pages.controls.TablesPage;
import io.github.logeshlodi.hybrid.practice.ControlUrls;

/** A static table, a sortable one (the-internet) and a paginated one with search (LetCode). */
public class TablesTest extends TestBase {

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class, description = "Read a static table by header and row")
    public void staticTable() {
        TablesPage page = new TablesPage(driver()).open(ControlUrls.theInternet("tables"));

        assertThat(page.rowCount("table1")).isEqualTo(4);
        assertThat(page.cell("table1", "Bach", "Email")).isEqualTo("fbach@yahoo.com");
        assertThat(page.column("table1", "Due")).containsExactly("$50.00", "$51.00", "$100.00", "$50.00");
    }

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class, description = "Sort a table by clicking a header")
    public void sortableTable() {
        TablesPage page = new TablesPage(driver()).open(ControlUrls.theInternet("tables"));

        List<String> sorted = page.sortBy("table2", "Last Name").column("table2", "Last Name");

        assertThat(sorted).isSorted();
    }

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class, description = "Read every page of a paginated table")
    public void paginatedTable() {
        PaginatedTablePage page = new PaginatedTablePage(driver()).open(ControlUrls.letcode("advancedtable"));
        int total = page.totalEntries();

        List<String> all = page.allNames();

        assertThat(all).hasSize(total).doesNotHaveDuplicates();
    }

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class, description = "Search, page size and sort of a data table")
    public void searchPageSizeAndSort() {
        PaginatedTablePage page = new PaginatedTablePage(driver()).open(ControlUrls.letcode("advancedtable"));

        assertThat(page.showEntries("10").rowsOnThisPage()).isEqualTo(10);
        List<String> sorted = page.sortByName().namesOnThisPage();
        Collator collator = Collator.getInstance(Locale.ENGLISH);
        assertThat(sorted).satisfiesAnyOf(
                names -> assertThat(names).isSortedAccordingTo(collator),
                names -> assertThat(names).isSortedAccordingTo(collator.reversed()));
        assertThat(page.search("London").rowsOnThisPage()).isPositive();
        assertThat(page.rowTexts()).allMatch(row -> row.toLowerCase(Locale.ROOT).contains("london"));
    }
}
