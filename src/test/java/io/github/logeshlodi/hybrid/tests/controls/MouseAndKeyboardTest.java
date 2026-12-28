package io.github.logeshlodi.hybrid.tests.controls;

import static org.assertj.core.api.Assertions.assertThat;

import org.openqa.selenium.Keys;
import org.testng.annotations.Test;

import io.github.logeshlodi.hybrid.base.TestBase;
import io.github.logeshlodi.hybrid.listeners.RetryAnalyzer;
import io.github.logeshlodi.hybrid.pages.controls.ContextMenuPage;
import io.github.logeshlodi.hybrid.pages.controls.DragAndDropPage;
import io.github.logeshlodi.hybrid.pages.controls.HoversPage;
import io.github.logeshlodi.hybrid.pages.controls.InfiniteScrollPage;
import io.github.logeshlodi.hybrid.pages.controls.KeyPressesPage;
import io.github.logeshlodi.hybrid.pages.controls.MouseActionsPage;
import io.github.logeshlodi.hybrid.pages.controls.SliderPage;
import io.github.logeshlodi.hybrid.practice.ControlUrls;

/**
 * The Actions API: hover, right-click, double-click, drag and drop, a slider, keys and scrolling
 * (the-internet, Test Pages and a jQuery UI demo).
 */
public class MouseAndKeyboardTest extends TestBase {

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class, description = "Hover shows a hidden caption")
    public void hover() {
        HoversPage page = new HoversPage(driver()).open(ControlUrls.theInternet("hovers"));
        assertThat(page.captionIsShown(2)).isFalse();

        assertThat(page.hoverAndReadCaption(2)).isEqualTo("name: user2");
    }

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class, description = "Right-click opens a custom menu")
    public void rightClickMenu() {
        String alert = new ContextMenuPage(driver()).open(ControlUrls.theInternet("context_menu")).rightClickBox();

        assertThat(alert).isEqualTo("You selected a context menu");
    }

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class, description = "Double-click, right-click and hover events")
    public void doubleClickAndContextClick() {
        MouseActionsPage page = new MouseActionsPage(driver()).open(ControlUrls.testPages("pages/interaction/javascript-events/"));

        assertThat(page.doubleClickButton().statusOf("ondoubleclick")).isNotBlank();
        assertThat(page.rightClickButton().statusOf("oncontextmenu")).isNotBlank();
        assertThat(page.hoverButton().statusOf("onmouseover")).isNotBlank();
    }

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class, description = "Drag one box onto another")
    public void dragAndDrop() {
        DragAndDropPage page = new DragAndDropPage(driver()).open(ControlUrls.jqueryUi("droppable/default.html"));
        assertThat(page.targetText()).isEqualTo("Drop here");

        assertThat(page.dragOntoTarget().targetText()).isEqualTo("Dropped!");
    }

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class, description = "A slider moved by keys and by dragging")
    public void slider() {
        SliderPage page = new SliderPage(driver()).open(ControlUrls.theInternet("horizontal_slider"));

        assertThat(page.pressRight(3).shownValue()).as("three steps of 0.5").isEqualTo("1.5");
        assertThat(page.dragToTheEnd().shownValue()).isEqualTo("5");
    }

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class, description = "Special keys: Tab, Enter, Escape")
    public void keys() {
        KeyPressesPage page = new KeyPressesPage(driver()).open(ControlUrls.theInternet("key_presses"));

        assertThat(page.pressInBox(Keys.TAB).result()).isEqualTo("You entered: TAB");
        assertThat(page.pressWithActions(Keys.ESCAPE).result()).isEqualTo("You entered: ESCAPE");
    }

    @Test(groups = {"live", "controls"}, retryAnalyzer = RetryAnalyzer.class, description = "Scrolling loads more content")
    public void infiniteScroll() {
        InfiniteScrollPage page = new InfiniteScrollPage(driver()).open(ControlUrls.theInternet("infinite_scroll"));
        int before = page.paragraphs();

        page.scrollToBottomAndWaitForMore().scrollToLastParagraph();

        assertThat(page.paragraphs()).isGreaterThan(before);
        assertThat(page.scrollY()).isPositive();
    }
}
