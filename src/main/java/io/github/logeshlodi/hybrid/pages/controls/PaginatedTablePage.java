package io.github.logeshlodi.hybrid.pages.controls;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import io.github.logeshlodi.hybrid.pages.BasePage;

/**
 * A paginated, sortable, searchable table: LetCode's advanced table (letcode.in/advancedtable).
 *
 * <p>Only one page of rows is in the HTML at a time. To read them all, read a page, press "Next",
 * wait until the rows change, and stop when "Next" is disabled. Dec 2026: added for the controls
 * examples.
 */
public class PaginatedTablePage extends BasePage {

    private static final By ROWS = By.cssSelector("#advancedtable tbody tr");
    private static final By NAMES = By.cssSelector("#advancedtable tbody tr td:nth-child(2)");
    private static final By NEXT = By.xpath("//button[normalize-space()='Next']");
    private static final By INFO = By.xpath("//div[starts-with(normalize-space(),'Showing ')]");

    public PaginatedTablePage(WebDriver driver) {
        super(driver);
    }

    public PaginatedTablePage open(String url) {
        driver.get(url);
        wait.until(ExpectedConditions.visibilityOfElementLocated(ROWS));
        return this;
    }

    public int rowsOnThisPage() {
        return driver.findElements(ROWS).size();
    }

    /** "Showing 1 to 5 of 47 entries". */
    public String info() {
        return driver.findElement(INFO).getText().trim();
    }

    /** The total from the info line: 47 in "Showing 1 to 5 of 47 entries". */
    public int totalEntries() {
        // Only the line itself: its parent also holds the page buttons ("... 9 10 Next").
        java.util.regex.Matcher total = java.util.regex.Pattern.compile("of (\\d+) entries").matcher(info());
        if (!total.find()) {
            throw new IllegalStateException("No total in the table's info line");
        }
        return Integer.parseInt(total.group(1));
    }

    public List<String> namesOnThisPage() {
        return driver.findElements(NAMES).stream().map(WebElement::getText).map(String::trim).toList();
    }

    /** Every university name, page by page, until "Next" is disabled. */
    public List<String> allNames() {
        List<String> all = new ArrayList<>(namesOnThisPage());
        for (int guard = 0; guard < 100 && driver.findElement(NEXT).isEnabled(); guard++) {
            String firstBefore = namesOnThisPage().get(0);
            click(driver.findElement(NEXT));
            wait.until(d -> !namesOnThisPage().isEmpty() && !namesOnThisPage().get(0).equals(firstBefore));
            all.addAll(namesOnThisPage());
        }
        return all;
    }

    /** Clicks the "UNIVERSITY NAME" header to sort by it. */
    public PaginatedTablePage sortByName() {
        String firstBefore = namesOnThisPage().get(0);
        click(driver.findElement(By.xpath("//table[@id='advancedtable']//th[starts-with(normalize-space(),'UNIVERSITY NAME')]")));
        wait.until(d -> !namesOnThisPage().get(0).equals(firstBefore));
        return this;
    }

    /** Types into the search box and waits until every row shown has the text in one of its cells. */
    public PaginatedTablePage search(String text) {
        type(driver.findElement(By.cssSelector("input[type='search']")), text);
        String lower = text.toLowerCase(Locale.ROOT);
        wait.until(d -> rowTexts().stream().allMatch(row -> row.toLowerCase(Locale.ROOT).contains(lower)));
        return this;
    }

    /** The whole text of each row shown, all cells together. */
    public List<String> rowTexts() {
        return driver.findElements(ROWS).stream().map(WebElement::getText).toList();
    }

    /** Changes "Show 5 entries" to another page size. */
    public PaginatedTablePage showEntries(String size) {
        new Select(driver.findElement(By.xpath("//span[normalize-space()='Show']/following-sibling::select"))).selectByValue(size);
        wait.until(d -> rowsOnThisPage() == Integer.parseInt(size));
        return this;
    }
}
