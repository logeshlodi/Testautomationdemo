package io.github.logeshlodi.hybrid.dataproviders;

import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.Map;

import org.testng.annotations.DataProvider;

import io.github.logeshlodi.hybrid.model.FormData;
import io.github.logeshlodi.hybrid.testdata.ExcelReader;

/**
 * TestNG data providers for the controls examples, read from
 * {@code src/test/resources/testdata/controls-data.xlsx}.
 *
 * <p>Dec 2026: added with the controls examples, the same way as {@link LoginDataProviders}: each
 * sheet row becomes one run of the test. "WebForm" rows become {@link FormData} records, so the
 * test method takes one object instead of nine strings. Every value is made-up practice data; the
 * SecureLogin sheet holds only the login that the-internet prints on its own login page.
 */
public final class ControlDataProviders {

    public static final String WORKBOOK = "testdata/controls-data.xlsx";

    private ControlDataProviders() {
    }

    /** Sheet "WebForm": one {@link FormData} per row. */
    @DataProvider(name = "webForms")
    public static Iterator<Object[]> webForms() {
        try (ExcelReader reader = new ExcelReader(workbookPath())) {
            return reader.readRows("WebForm").stream()
                    .map(row -> new Object[] {new FormData(row.get("text"), row.get("password"), row.get("textarea"),
                            row.get("dropdown"), row.get("datalist"), row.get("checkbox"), row.get("radio"),
                            row.get("slider"), row.get("date"))})
                    .toList()
                    .iterator();
        }
    }

    /** Sheet "Autocomplete": letters to type, suggestion to pick. */
    @DataProvider(name = "autocomplete")
    public static Iterator<Object[]> autocomplete() {
        return rows("Autocomplete", "letters", "pick");
    }

    /** Sheet "SecureLogin": username, password, expectedMessage. */
    @DataProvider(name = "secureLogins")
    public static Iterator<Object[]> secureLogins() {
        return rows("SecureLogin", "username", "password", "expectedMessage");
    }

    private static Iterator<Object[]> rows(String sheet, String... columns) {
        try (ExcelReader reader = new ExcelReader(workbookPath())) {
            return reader.readRows(sheet).stream().map(row -> values(row, columns)).toList().iterator();
        }
    }

    private static Object[] values(Map<String, String> row, String... columns) {
        Object[] values = new Object[columns.length];
        for (int i = 0; i < columns.length; i++) {
            values[i] = row.getOrDefault(columns[i], "");
        }
        return values;
    }

    static Path workbookPath() {
        URL url = ControlDataProviders.class.getClassLoader().getResource(WORKBOOK);
        if (url == null) {
            throw new IllegalStateException(WORKBOOK + " is not on the test classpath");
        }
        try {
            return Path.of(url.toURI());
        } catch (URISyntaxException e) {
            throw new IllegalStateException(e);
        }
    }
}
