package io.github.logeshlodi.hybrid.model;

/**
 * One row of the "WebForm" sheet in controls-data.xlsx: what to type, pick and tick in
 * Selenium's web form. A record, because a data row has no behaviour and never changes.
 *
 * @param text      the text box
 * @param password  the password box (made-up practice value)
 * @param textarea  the multi-line text area
 * @param dropdown  visible text of the option in the native dropdown
 * @param datalist  value typed into the input with a suggestion list
 * @param checkbox  "Y" to tick the second check box
 * @param radio     "1" or "2": which radio button to choose
 * @param slider    value 0 to 10 for the range slider
 * @param date      date typed into the date field, MM/DD/YYYY
 */
public record FormData(String text, String password, String textarea, String dropdown, String datalist,
                       String checkbox, String radio, String slider, String date) {
}
