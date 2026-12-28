package io.github.logeshlodi.hybrid.utils;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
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
 *   <li>Restored from the old version: the old class listed a hook for every kind of browser
 *       event (find, type, back and forward, refresh, scripts, alerts, window switches, reading
 *       text, screenshots). The same events are listed below with their Selenium 4 names, so the
 *       class still shows everything a listener can watch.</li>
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
    public void afterFindElement(WebDriver driver, By locator, WebElement result) {
        LOG.debug("Found element {}", locator);
    }

    @Override
    public void afterSendKeys(WebElement element, CharSequence... keysToSend) {
        LOG.debug("Typed into the element");
    }

    @Override
    public void afterBack(WebDriver.Navigation navigation) {
        LOG.debug("Navigated back");
    }

    @Override
    public void beforeForward(WebDriver.Navigation navigation) {
        LOG.debug("Navigating forward");
    }

    @Override
    public void afterForward(WebDriver.Navigation navigation) {
        LOG.debug("Navigated forward");
    }

    @Override
    public void afterRefresh(WebDriver.Navigation navigation) {
        LOG.debug("Page refreshed");
    }

    @Override
    public void beforeExecuteScript(WebDriver driver, String script, Object[] args) {
        LOG.debug("Running script: {}", script);
    }

    @Override
    public void afterExecuteScript(WebDriver driver, String script, Object[] args, Object result) {
        LOG.debug("Script finished");
    }

    @Override
    public void beforeAccept(Alert alert) {
        LOG.debug("Accepting the alert");
    }

    @Override
    public void afterAccept(Alert alert) {
        LOG.debug("Alert accepted");
    }

    @Override
    public void beforeDismiss(Alert alert) {
        LOG.debug("Dismissing the alert");
    }

    @Override
    public void afterDismiss(Alert alert) {
        LOG.debug("Alert dismissed");
    }

    @Override
    public void beforeWindow(WebDriver.TargetLocator targetLocator, String nameOrHandle) {
        LOG.debug("Switching to window {}", nameOrHandle);
    }

    @Override
    public void afterWindow(WebDriver.TargetLocator targetLocator, String nameOrHandle, WebDriver driver) {
        LOG.debug("Switched to window {}", nameOrHandle);
    }

    @Override
    public void beforeGetText(WebElement element) {
        LOG.debug("Reading the text of {}", element);
    }

    @Override
    public void afterGetText(WebElement element, String result) {
        LOG.debug("Read text: '{}'", result);
    }

    @Override
    public <X> void beforeGetScreenshotAs(WebDriver driver, OutputType<X> target) {
        LOG.debug("Taking a screenshot");
    }

    @Override
    public <X> void afterGetScreenshotAs(WebDriver driver, OutputType<X> target, X screenshot) {
        LOG.debug("Screenshot taken");
    }

    @Override
    public void onError(Object target, Method method, Object[] args, InvocationTargetException e) {
        LOG.debug("{} failed: {}", method.getName(), e.getTargetException().getMessage());
    }
}
