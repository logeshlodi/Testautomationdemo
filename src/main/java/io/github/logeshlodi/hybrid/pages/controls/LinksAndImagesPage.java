package io.github.logeshlodi.hybrid.pages.controls;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import io.github.logeshlodi.hybrid.pages.BasePage;

/**
 * Links and broken images on the-internet: {@code /status_codes} (links to pages that answer
 * 200, 301, 404 and 500) and {@code /broken_images} (three pictures, two of them missing).
 *
 * <p>Selenium cannot see an HTTP status. A broken-link check reads each link's href and asks the
 * server with Java's own HTTP client; a broken-image check asks the browser whether the picture
 * has a size ({@code naturalWidth} is 0 when it did not load). Dec 2026: added for the controls examples.
 */
public class LinksAndImagesPage extends BasePage {

    private static final HttpClient HTTP = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NEVER)
            .connectTimeout(Duration.ofSeconds(20))
            .build();

    public LinksAndImagesPage(WebDriver driver) {
        super(driver);
    }

    public LinksAndImagesPage open(String url) {
        driver.get(url);
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("content")));
        return this;
    }

    /** Clicks a link by its text and returns the address of the page it opens. */
    public String followLink(String text) {
        click(driver.findElement(By.linkText(text)));
        wait.until(ExpectedConditions.urlContains(text));
        return driver.getCurrentUrl();
    }

    /** Every link in the page content with the HTTP status its address answers (redirects not followed). */
    public Map<String, Integer> contentLinkStatuses() {
        Map<String, Integer> statuses = new LinkedHashMap<>();
        for (WebElement link : driver.findElements(By.cssSelector("#content ul a"))) {
            String href = link.getDomProperty("href");
            statuses.put(link.getText().trim(), status(href));
        }
        return statuses;
    }

    static int status(String url) {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(30))
                    .method("HEAD", HttpRequest.BodyPublishers.noBody()).build();
            return HTTP.send(request, HttpResponse.BodyHandlers.discarding()).statusCode();
        } catch (IOException e) {
            return -1;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return -1;
        }
    }

    /** The src of every picture in the content that did not load (naturalWidth 0). */
    public List<String> brokenImages() {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        List<WebElement> images = driver.findElements(By.cssSelector("#content img"));
        wait.until(d -> images.stream().allMatch(img -> Boolean.TRUE.equals(js.executeScript("return arguments[0].complete;", img))));
        return images.stream()
                .filter(img -> ((Number) js.executeScript("return arguments[0].naturalWidth;", img)).intValue() == 0)
                .map(img -> img.getDomAttribute("src"))
                .toList();
    }

    public int imageCount() {
        return driver.findElements(By.cssSelector("#content img")).size();
    }
}
