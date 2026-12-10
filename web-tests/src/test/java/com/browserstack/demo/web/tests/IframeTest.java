package com.browserstack.demo.web.tests;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.testng.annotations.Test;

import com.browserstack.demo.web.BaseTest;
import com.browserstack.demo.web.Config;

public class IframeTest extends BaseTest {
    private static final String IFRAME_URL = Config.pageUrl("iframe.html");

    private void waitForLoaded(WebElement badge, long seconds, String message) {
        waitFor(seconds).withMessage(message)
                .until(d -> badge.getText().toLowerCase().contains("loaded"));
    }

    @Test(description = "iframe lifecycle: loads example.com, status becomes loaded, content extracted")
    public void iframeLifecycle() {
        driver.get(IFRAME_URL);
        WebElement badge = visible(By.id("iframe-load-status"), 5);
        waitForLoaded(badge, 10, "iframe did not fire load event within 10s");
        assertTrue(badge.getText().toLowerCase().contains("loaded"));

        WebElement iframe = driver.findElement(By.id("cross-origin-frame"));
        assertTrue(iframe.getAttribute("src").contains("example.com"), "iframe src should be example.com");
        scrollIntoView(iframe);

        driver.switchTo().frame(iframe);
        String title = (String) ((JavascriptExecutor) driver).executeScript("return document.title;");
        String body = driver.findElement(By.tagName("body")).getText();
        driver.switchTo().defaultContent();

        System.out.println("example.com iframe title: " + title);
        assertFalse(title.isEmpty(), "iframe title should be non-empty");
        assertFalse(body.isEmpty(), "iframe body should be non-empty");
    }

    @Test(description = "iframe src changes reactively when select changes, wikipedia content extracted")
    public void iframeSrcChanges() {
        driver.get(IFRAME_URL);
        WebElement badge = driver.findElement(By.id("iframe-load-status"));
        waitForLoaded(badge, 10, "initial iframe load timed out");

        WebElement iframe = driver.findElement(By.id("cross-origin-frame"));
        scrollIntoView(iframe);

        ((JavascriptExecutor) driver).executeScript(
                "const sel = document.getElementById('iframe-url-select');"
                        + "sel.value = 'https://en.wikipedia.org/wiki/Main_Page';"
                        + "sel.dispatchEvent(new Event('change', { bubbles: true }));");

        // The loading->loaded transition is too fast to observe, so wait for the final state.
        waitForLoaded(badge, 20, "wikipedia iframe did not finish loading within 20s");
        assertTrue(iframe.getAttribute("src").contains("wikipedia"), "iframe src should be wikipedia");

        driver.switchTo().frame(iframe);
        String title = (String) ((JavascriptExecutor) driver).executeScript("return document.title;");
        String body = driver.findElement(By.tagName("body")).getText();
        driver.switchTo().defaultContent();

        assertFalse(title.isEmpty(), "wikipedia title should be non-empty");
        assertFalse(body.isEmpty(), "wikipedia body should be non-empty");
    }
}
