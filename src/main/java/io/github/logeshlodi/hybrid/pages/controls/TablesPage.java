package io.github.logeshlodi.hybrid.pages.controls;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import io.github.logeshlodi.hybrid.pages.BasePage;

/**
 * Web tables (the-internet.herokuapp.com/tables): table 1 has no classes, table 2 has a class on
 * every cell; both sort when a header is clicked.
 *
 * <p>Read a table by rows and cells, find a row by a cell's text, and find a column by its header
 * text instead of a fixed number, so a new column does not break the test.
 * Dec 2026: added for the controls examples.
 */
public class TablesPage extends BasePage {

    public TablesPage(WebDriver driver) {
        super(driver);
    }

    public TablesPage open(String url) {
        driver.get(url);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("table1")));
        return this;
    }

    public int rowCount(String tableId) {
        return driver.findElements(By.cssSelector("#" + tableId + " tbody tr")).size();
    }

    /** The 1-based number of the column whose header is this text. */
    public int columnNumber(String tableId, String header) {
        List<WebElement> headers = driver.findElements(By.cssSelector("#" + tableId + " thead th"));
        for (int i = 0; i < headers.size(); i++) {
            if (headers.get(i).getText().trim().equals(header)) {
                return i + 1;
            }
        }
        throw new IllegalArgumentException("No column '" + header + "' in #" + tableId);
    }

    /** Every value of one column, top to bottom. */
    public List<String> column(String tableId, String header) {
        int n = columnNumber(tableId, header);
        return driver.findElements(By.cssSelector("#" + tableId + " tbody tr td:nth-child(" + n + ")"))
                .stream().map(WebElement::getText).map(String::trim).toList();
    }

    /** The value in column {@code header} of the row whose "Last Name" is {@code lastName}. */
    public String cell(String tableId, String lastName, String header) {
        int n = columnNumber(tableId, header);
        return driver.findElement(By.xpath("//table[@id='" + tableId + "']/tbody/tr[td[1][normalize-space()='"
                + lastName + "']]/td[" + n + "]")).getText().trim();
    }

    /** Clicks a header to sort by that column. */
    public TablesPage sortBy(String tableId, String header) {
        click(driver.findElement(By.xpath("//table[@id='" + tableId + "']/thead//th[normalize-space()='" + header + "']")));
        return this;
    }
}
