package io.github.logeshlodi.hybrid.utils;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.events.WebDriverListener;

/**
 * Logs what the browser is asked to do: navigations, finds, clicks and typing.
 *
 * <p>What changed and why: the old class implemented Selenium 4's {@link WebDriverListener} but
 * kept the method names of Selenium 3's {@code WebDriverEventListener} (beforeNavigateTo,
 * beforeClickOn, onException...). Those names are not part of the new interface, so none of them
 * was ever called, and the listener was never registered either. These methods are the real
 * Selenium 4 hooks, and {@code DriverFactory} registers the listener with EventFiringDecorator.
 *
 * <p>Other choices:
 * <ul>
 *   <li>A logger instead of System.out, so the level can be turned up or down
 *       (see log4j2.properties) and lines land in target/logs too.</li>
 *   <li>Typed text is never logged, only its length: it may be a password.</li>
 *   <li>No screenshot in {@link #onError}: explicit waits poll findElement, so "no such element"
 *       is a normal event while waiting. Screenshots are taken once, when a test fails, by the
 *       Extent listener.</li>
 * </ul>
 */
public class WebEventListener implements WebDriverListener {

    private static final Logger LOG = LogManager.getLogger(WebEventListener.class);

    @Override
    public void beforeGet(WebDriver driver, String url) {
        LOG.info("Navigating to {}", url);
    }

    @Override
    public void afterGet(WebDriver driver, String url) {
        LOG.debug("Navigated to {}", url);
    }

    @Override
    public void beforeFindElement(WebDriver driver, By locator) {
        LOG.debug("Finding element {}", locator);
    }

    @Override
    public void beforeClick(WebElement element) {
        LOG.debug("Clicking {}", element);
    }

    @Override
    public void afterClick(WebElement element) {
        LOG.debug("Clicked");
    }

    @Override
    public void beforeSendKeys(WebElement element, CharSequence... keysToSend) {
        int length = 0;
        if (keysToSend != null) {
            for (CharSequence keys : keysToSend) {
                length += keys == null ? 0 : keys.length();
            }
        }
        LOG.debug("Typing {} characters", length);
    }

    @Override
    public void beforeBack(WebDriver.Navigation navigation) {
        LOG.debug("Navigating back");
    }

    @Override
    public void beforeRefresh(WebDriver.Navigation navigation) {
        LOG.debug("Refreshing the page");
    }

    @Override
    public void onError(Object target, Method method, Object[] args, InvocationTargetException e) {
        LOG.debug("{} failed: {}", method.getName(), e.getTargetException().getMessage());
    }
}
