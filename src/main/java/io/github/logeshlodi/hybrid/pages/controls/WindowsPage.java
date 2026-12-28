package io.github.logeshlodi.hybrid.pages.controls;

import java.util.Set;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WindowType;
import org.openqa.selenium.support.ui.ExpectedConditions;

import io.github.logeshlodi.hybrid.pages.BasePage;

/**
 * New windows and tabs (the-internet.herokuapp.com/windows).
 *
 * <p>Each window or tab has a handle. After a click opens one, the driver still looks at the old
 * window: find the new handle and switch to it. Selenium 4 can also open a tab itself with
 * {@code switchTo().newWindow(WindowType.TAB)}. Dec 2026: added for the controls examples.
 */
public class WindowsPage extends BasePage {

    public WindowsPage(WebDriver driver) {
        super(driver);
    }

    public WindowsPage open(String url) {
        driver.get(url);
        wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Click Here")));
        return this;
    }

    /** Clicks the link, switches to the window it opened and returns that window's heading. */
    public String openNewWindowAndReadHeading() {
        String original = driver.getWindowHandle();
        Set<String> before = driver.getWindowHandles();
        click(driver.findElement(By.linkText("Click Here")));
        wait.until(ExpectedConditions.numberOfWindowsToBe(before.size() + 1));
        String opened = driver.getWindowHandles().stream().filter(h -> !before.contains(h)).findFirst().orElseThrow();
        driver.switchTo().window(opened);
        String heading = wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("h3"))).getText().trim();
        driver.close();                       // closes only the new window
        driver.switchTo().window(original);   // a closed window cannot be used: switch back
        return heading;
    }

    /** Opens a new empty tab with Selenium 4, loads the address there and returns its title. */
    public String openInNewTab(String url) {
        driver.switchTo().newWindow(WindowType.TAB);
        driver.get(url);
        return driver.getTitle();
    }

    public int windowCount() {
        return driver.getWindowHandles().size();
    }
}
