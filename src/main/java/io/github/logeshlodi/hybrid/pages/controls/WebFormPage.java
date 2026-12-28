package io.github.logeshlodi.hybrid.pages.controls;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import io.github.logeshlodi.hybrid.model.FormData;
import io.github.logeshlodi.hybrid.pages.BasePage;

/**
 * Selenium's own practice form (www.selenium.dev/selenium/web/web-form.html): text box, password,
 * text area, disabled and read-only fields, a native dropdown, a datalist, check boxes, radio
 * buttons, a range slider, a date field and a submit button, all on one page.
 *
 * <p>Dec 2026: added for the controls examples. {@link #fill(FormData)} takes one Excel row, which
 * is the hybrid idea of this project: the page object knows how, the workbook says what.
 */
public class WebFormPage extends BasePage {

    @FindBy(id = "my-text-id")
    private WebElement text;

    @FindBy(name = "my-password")
    private WebElement password;

    @FindBy(name = "my-textarea")
    private WebElement textarea;

    @FindBy(name = "my-disabled")
    private WebElement disabled;

    @FindBy(name = "my-readonly")
    private WebElement readonly;

    @FindBy(name = "my-select")
    private WebElement dropdown;

    @FindBy(name = "my-datalist")
    private WebElement datalist;

    @FindBy(id = "my-check-1")
    private WebElement checkbox1;

    @FindBy(id = "my-check-2")
    private WebElement checkbox2;

    @FindBy(id = "my-radio-1")
    private WebElement radio1;

    @FindBy(id = "my-radio-2")
    private WebElement radio2;

    @FindBy(name = "my-range")
    private WebElement slider;

    @FindBy(name = "my-date")
    private WebElement date;

    @FindBy(css = "button[type='submit']")
    private WebElement submit;

    public WebFormPage(WebDriver driver) {
        super(driver);
    }

    public WebFormPage open(String url) {
        driver.get(url);
        wait.until(ExpectedConditions.visibilityOf(submit));
        return this;
    }

    /** Types, picks and ticks everything one Excel row asks for. */
    public WebFormPage fill(FormData data) {
        type(text, data.text());
        type(password, data.password());
        type(textarea, data.textarea());
        new Select(dropdown).selectByVisibleText(data.dropdown());
        type(datalist, data.datalist());
        setChecked(checkbox2, "Y".equalsIgnoreCase(data.checkbox()));
        click("2".equals(data.radio()) ? radio2 : radio1);
        setSlider(Integer.parseInt(data.slider()));
        type(date, data.date());
        // The date field opens a calendar pop-up; Escape closes it so it does not cover the button.
        date.sendKeys(Keys.ESCAPE);
        return this;
    }

    /** Presses Submit and returns the text of the "Form submitted" page ("Received!"). */
    public String submit() {
        click(submit);
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("message"))).getText().trim();
    }

    /** Ticks or unticks a check box: click only when it is not already in the wanted state. */
    public WebFormPage setChecked(WebElement box, boolean checked) {
        if (box.isSelected() != checked) {
            click(box);
        }
        return this;
    }

    /**
     * A range slider has no text to type. Keys work like a user's: Home goes to the minimum, then
     * each Arrow Right adds one step (this slider goes from 0 to 10 in steps of 1).
     */
    public WebFormPage setSlider(int value) {
        slider.sendKeys(Keys.HOME);
        for (int i = 0; i < value; i++) {
            slider.sendKeys(Keys.ARROW_RIGHT);
        }
        return this;
    }

    public String textValue() {
        return text.getDomProperty("value");
    }

    public String textareaValue() {
        return textarea.getDomProperty("value");
    }

    public String sliderValue() {
        return slider.getDomProperty("value");
    }

    public String selectedOption() {
        return new Select(dropdown).getFirstSelectedOption().getText();
    }

    public boolean isCheckbox1Checked() {
        return checkbox1.isSelected();
    }

    public boolean isCheckbox2Checked() {
        return checkbox2.isSelected();
    }

    public boolean isRadio1Selected() {
        return radio1.isSelected();
    }

    public boolean isRadio2Selected() {
        return radio2.isSelected();
    }

    /** A disabled field cannot be typed in: isEnabled() is false. */
    public boolean isDisabledFieldEnabled() {
        return disabled.isEnabled();
    }

    /** A read-only field is enabled but keeps its value: the readonly attribute is set. */
    public String readonlyAttribute() {
        return readonly.getDomAttribute("readonly");
    }

    /** Keyboard shortcut: Ctrl+A selects all the text in the box, Delete removes it. */
    public WebFormPage clearTextWithShortcut() {
        text.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        text.sendKeys(Keys.DELETE);
        return this;
    }

    public WebFormPage typeText(String value) {
        type(text, value);
        return this;
    }

    /** All the options of the native dropdown, as the user reads them. */
    public java.util.List<String> dropdownOptions() {
        return new Select(dropdown).getOptions().stream().map(WebElement::getText).map(String::trim).toList();
    }

    /** Picks an option by its value attribute, then by its position; two more ways than visible text. */
    public WebFormPage selectByValue(String value) {
        new Select(dropdown).selectByValue(value);
        return this;
    }

    public WebFormPage selectByIndex(int index) {
        new Select(dropdown).selectByIndex(index);
        return this;
    }
}
