package io.github.logeshlodi.hybrid.testdata;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * Framework test (no browser) for ExcelReader. It works on a temporary copy of the workbook,
 * so the write methods never change the file in the repository.
 */
// Each method works on its own temporary copy held in the fields below. The parallel profile
// runs methods of one class on several threads that share this instance, so the class runs
// its methods on one thread to keep one method's cleanup from closing another's workbook.
@Test(singleThreaded = true)
public class ExcelReaderTest {

    private Path copy;
    private ExcelReader reader;

    @BeforeMethod(alwaysRun = true)
    public void copyWorkbook() throws IOException {
        copy = Files.createTempFile("login-data", ".xlsx");
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("testdata/login-data.xlsx")) {
            Files.copy(in, copy, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }
        reader = new ExcelReader(copy);
    }

    @AfterMethod(alwaysRun = true)
    public void deleteCopy() throws IOException {
        reader.close();
        Files.deleteIfExists(copy);
    }

    @Test(groups = "unit")
    public void readsCellsByHeaderAndByIndex() {
        assertThat(reader.getCellData("ValidLogin", "username", 2)).isEqualTo("Admin");
        assertThat(reader.getCellData("ValidLogin", 0, 1)).isEqualTo("username");
    }

    @Test(groups = "unit")
    public void missingSheetsRowsAndColumnsGiveEmptyText() {
        assertThat(reader.getCellData("NoSuchSheet", "username", 2)).isEmpty();
        assertThat(reader.getCellData("ValidLogin", "noSuchColumn", 2)).isEmpty();
        assertThat(reader.getCellData("ValidLogin", "username", 99)).isEmpty();
        assertThat(reader.getRowCount("NoSuchSheet")).isZero();
    }

    @Test(groups = "unit")
    public void readRowsMapsHeadersToValues() {
        assertThat(reader.readRows("InvalidLogin"))
                .isNotEmpty()
                .allSatisfy(row -> assertThat(row).containsKeys("username", "password", "expectedError"));
    }

    @Test(groups = "unit")
    public void writesAndReadsBack() {
        assertThat(reader.addSheet("Results")).isTrue();
        assertThat(reader.addColumn("Results", "status")).isTrue();
        assertThat(reader.setCellData("Results", "status", 2, "PASS")).isTrue();

        try (ExcelReader again = new ExcelReader(copy)) {
            assertThat(again.getCellData("Results", "status", 2)).isEqualTo("PASS");
            assertThat(again.getCellRowNum("Results", "status", "pass")).isEqualTo(2);
            assertThat(again.getColumnCount("Results")).isEqualTo(1);
        }
        assertThat(reader.removeSheet("Results")).isTrue();
        assertThat(reader.isSheetExist("Results")).isFalse();
    }
}
