package io.github.logeshlodi.hybrid.testdata;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.FormulaEvaluator;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

/**
 * Reads and writes test data in an .xlsx (or .xls) workbook with Apache POI.
 *
 * <p>This is the widely shared "Xls_Reader" utility the project started with ({@code ExelReader}),
 * kept with the same methods so the lessons still apply, and rewritten where it was wrong:
 * <ul>
 *   <li>Cell text comes from {@link DataFormatter}, which returns what Excel shows. The old code
 *       compared {@code getCellType().name()} strings, built dates by hand with a bug
 *       ({@code cal.get(MONTH) + 1} was string concatenation, so March became "21"), and
 *       {@code getCellType().BLANK != null} was always true, so booleans came back as "".</li>
 *   <li>Rows and columns are 1-based like Excel (row 1 is the header), as before; a missing
 *       sheet, row or column gives "" instead of an error string pretending to be data.</li>
 *   <li>Files are opened and closed with try-with-resources. The old writer left streams open
 *       when an exception was thrown, and every error was hidden by printStackTrace().</li>
 *   <li>Commented-out hyperlink code and unused fields were removed.</li>
 *   <li>{@link #readRows(String)} is a modern addition: each row as a map of header to value,
 *       which is what a TestNG DataProvider usually wants.</li>
 * </ul>
 */
public class ExcelReader implements AutoCloseable {

    private final Path path;
    private final DataFormatter formatter = new DataFormatter();
    private final Workbook workbook;

    public ExcelReader(String path) {
        this(Path.of(path));
    }

    public ExcelReader(Path path) {
        this.path = path;
        try (InputStream in = Files.newInputStream(path)) {
            this.workbook = WorkbookFactory.create(in);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not open workbook " + path.toAbsolutePath(), e);
        }
    }

    /** Number of rows in a sheet, header included (0 when the sheet does not exist). */
    public int getRowCount(String sheetName) {
        Sheet sheet = workbook.getSheet(sheetName);
        return sheet == null ? 0 : sheet.getLastRowNum() + 1;
    }

    /** Text of a cell, found by the header text in row 1. {@code rowNum} is 1-based. */
    public String getCellData(String sheetName, String colName, int rowNum) {
        int colIndex = columnIndex(sheetName, colName);
        return colIndex < 0 ? "" : getCellData(sheetName, colIndex, rowNum);
    }

    /** Text of a cell by 0-based column index and 1-based row number (as in the original API). */
    public String getCellData(String sheetName, int colNum, int rowNum) {
        Sheet sheet = workbook.getSheet(sheetName);
        if (sheet == null || rowNum <= 0 || colNum < 0) {
            return "";
        }
        Row row = sheet.getRow(rowNum - 1);
        Cell cell = row == null ? null : row.getCell(colNum);
        if (cell == null) {
            return "";
        }
        FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();
        return formatter.formatCellValue(cell, evaluator).trim();
    }

    /** Every data row (row 2 onwards) as header-to-value pairs, in column order. */
    public List<Map<String, String>> readRows(String sheetName) {
        List<Map<String, String>> rows = new ArrayList<>();
        int columns = getColumnCount(sheetName);
        for (int rowNum = 2; rowNum <= getRowCount(sheetName); rowNum++) {
            Map<String, String> values = new LinkedHashMap<>();
            boolean empty = true;
            for (int colNum = 0; colNum < columns; colNum++) {
                String value = getCellData(sheetName, colNum, rowNum);
                values.put(getCellData(sheetName, colNum, 1), value);
                empty &= value.isEmpty();
            }
            if (!empty) {
                rows.add(values);
            }
        }
        return rows;
    }

    /** Writes a value into a cell found by header text, creating the row or cell if needed. */
    public boolean setCellData(String sheetName, String colName, int rowNum, String data) {
        Sheet sheet = workbook.getSheet(sheetName);
        int colIndex = columnIndex(sheetName, colName);
        if (sheet == null || colIndex < 0 || rowNum <= 0) {
            return false;
        }
        Row row = sheet.getRow(rowNum - 1);
        if (row == null) {
            row = sheet.createRow(rowNum - 1);
        }
        Cell cell = row.getCell(colIndex);
        if (cell == null) {
            cell = row.createCell(colIndex);
        }
        cell.setCellValue(data);
        save();
        return true;
    }

    public boolean addSheet(String sheetName) {
        if (isSheetExist(sheetName)) {
            return false;
        }
        workbook.createSheet(sheetName);
        save();
        return true;
    }

    public boolean removeSheet(String sheetName) {
        int index = workbook.getSheetIndex(sheetName);
        if (index < 0) {
            return false;
        }
        workbook.removeSheetAt(index);
        save();
        return true;
    }

    /** Adds a header cell at the end of row 1. */
    public boolean addColumn(String sheetName, String colName) {
        Sheet sheet = workbook.getSheet(sheetName);
        if (sheet == null) {
            return false;
        }
        Row header = sheet.getRow(0) == null ? sheet.createRow(0) : sheet.getRow(0);
        int next = Math.max(header.getLastCellNum(), 0);
        header.createCell(next).setCellValue(colName);
        save();
        return true;
    }

    /** Clears every cell of a column (0-based index), header included. */
    public boolean removeColumn(String sheetName, int colNum) {
        Sheet sheet = workbook.getSheet(sheetName);
        if (sheet == null) {
            return false;
        }
        for (Row row : sheet) {
            Cell cell = row.getCell(colNum);
            if (cell != null) {
                row.removeCell(cell);
            }
        }
        save();
        return true;
    }

    /** True when the sheet exists (also tries the name in upper case, as before). */
    public boolean isSheetExist(String sheetName) {
        return workbook.getSheet(sheetName) != null || workbook.getSheet(sheetName.toUpperCase()) != null;
    }

    /** Number of header cells in row 1, or -1 when the sheet or header row is missing. */
    public int getColumnCount(String sheetName) {
        Sheet sheet = workbook.getSheet(sheetName);
        if (sheet == null || sheet.getRow(0) == null) {
            return -1;
        }
        return sheet.getRow(0).getLastCellNum();
    }

    /** First 1-based row (from row 2) whose cell in {@code colName} equals {@code cellValue}, ignoring case. */
    public int getCellRowNum(String sheetName, String colName, String cellValue) {
        for (int rowNum = 2; rowNum <= getRowCount(sheetName); rowNum++) {
            if (getCellData(sheetName, colName, rowNum).equalsIgnoreCase(cellValue)) {
                return rowNum;
            }
        }
        return -1;
    }

    /** Releases the workbook. Use try-with-resources: {@code try (ExcelReader reader = new ExcelReader(path)) {...}} */
    @Override
    public void close() {
        try {
            workbook.close();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private int columnIndex(String sheetName, String colName) {
        Sheet sheet = workbook.getSheet(sheetName);
        Row header = sheet == null ? null : sheet.getRow(0);
        if (header == null) {
            return -1;
        }
        for (Cell cell : header) {
            if (formatter.formatCellValue(cell).trim().equals(colName.trim())) {
                return cell.getColumnIndex();
            }
        }
        return -1;
    }

    private void save() {
        try (OutputStream out = Files.newOutputStream(path)) {
            workbook.write(out);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save workbook " + path.toAbsolutePath(), e);
        }
    }
}
