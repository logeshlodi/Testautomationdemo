package io.github.logeshlodi.hybrid.dataproviders;

import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.Map;

import org.testng.annotations.DataProvider;

import io.github.logeshlodi.hybrid.testdata.ExcelReader;

/**
 * TestNG data providers that read rows from {@code src/test/resources/testdata/login-data.xlsx}.
 *
 * <p>What changed and why:
 * <ul>
 *   <li>The workbook path was {@code D:\Java Workplace\...}; it is now found on the test classpath.</li>
 *   <li>A failure to open the file used to be printed and then hit a NullPointerException; now the
 *       test fails with the real reason.</li>
 *   <li>The providers live here, not in the test class, so several test classes can share them.
 *       A test points at one with {@code dataProviderClass = LoginDataProviders.class}.</li>
 *   <li>The workbook used to hold a personal-looking password. It now holds only the demo
 *       site's published default admin login and made-up wrong values.</li>
 *   <li>Dec 2026: the rows follow the OrangeHRM demo the login tests now use: its published login
 *       (Admin / admin123, and "admin" to show the user name is not case sensitive), and wrong
 *       logins with its messages ("Invalid credentials", "Required").</li>
 * </ul>
 */
public final class LoginDataProviders {

    public static final String WORKBOOK = "testdata/login-data.xlsx";

    private LoginDataProviders() {
    }

    /** Sheet "ValidLogin": username, password. */
    @DataProvider(name = "validLogins")
    public static Iterator<Object[]> validLogins() {
        return rows("ValidLogin", "username", "password");
    }

    /** Sheet "InvalidLogin": username, password, expectedError. */
    @DataProvider(name = "invalidLogins")
    public static Iterator<Object[]> invalidLogins() {
        return rows("InvalidLogin", "username", "password", "expectedError");
    }

    private static Iterator<Object[]> rows(String sheet, String... columns) {
        try (ExcelReader reader = new ExcelReader(workbookPath())) {
            return reader.readRows(sheet).stream()
                    .map(row -> values(row, columns))
                    .toList()
                    .iterator();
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
        URL url = LoginDataProviders.class.getClassLoader().getResource(WORKBOOK);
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
