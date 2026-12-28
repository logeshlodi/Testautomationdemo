package io.github.logeshlodi.hybrid.pages.controls;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import io.github.logeshlodi.hybrid.pages.BasePage;

/**
 * A calendar date picker: jQuery UI's demo (jqueryui.com/resources/demos/datepicker/default.html).
 *
 * <p>The usual way: open the calendar, press "Next" until the title shows the wanted month and
 * year, then click the day. The field then holds the date as MM/DD/YYYY. Dec 2026: added for the
 * controls examples.
 */
public class DatePickerPage extends BasePage {

    private static final By FIELD = By.id("datepicker");
    private static final By CALENDAR = By.id("ui-datepicker-div");
    private static final DateTimeFormatter TITLE = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH);

    public DatePickerPage(WebDriver driver) {
        super(driver);
    }

    public DatePickerPage open(String url) {
        driver.get(url);
        wait.until(ExpectedConditions.visibilityOfElementLocated(FIELD));
        return this;
    }

    /** Opens the calendar, moves forward to the date's month (it must not be in the past), clicks the day. */
    public DatePickerPage pick(LocalDate date) {
        click(driver.findElement(FIELD));
        wait.until(ExpectedConditions.visibilityOfElementLocated(CALENDAR));
        String wanted = YearMonth.from(date).format(TITLE);
        for (int i = 0; i < 36 && !shownMonth().equals(wanted); i++) {
            click(driver.findElement(By.cssSelector("#ui-datepicker-div .ui-datepicker-next")));
        }
        By day = By.xpath("//div[@id='ui-datepicker-div']//td[not(contains(@class,'ui-datepicker-other-month'))]/a[text()='"
                + date.getDayOfMonth() + "']");
        click(wait.until(ExpectedConditions.elementToBeClickable(day)));
        return this;
    }

    /** "December 2026": the month and year the calendar shows. */
    public String shownMonth() {
        String month = driver.findElement(By.cssSelector("#ui-datepicker-div .ui-datepicker-month")).getText().trim();
        String year = driver.findElement(By.cssSelector("#ui-datepicker-div .ui-datepicker-year")).getText().trim();
        return month + " " + year;
    }

    public String value() {
        return driver.findElement(FIELD).getDomProperty("value");
    }
}
