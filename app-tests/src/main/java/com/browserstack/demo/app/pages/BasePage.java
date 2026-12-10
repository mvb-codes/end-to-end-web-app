package com.browserstack.demo.app.pages;

import java.time.Duration;
import java.util.function.Function;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;

/** Shared Android page helpers: UiSelector lookups, explicit waits, "wait until the UI is quiet". */
public class BasePage {
    protected static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(10);
    /** The page source must stop changing for this long before the next interaction. */
    private static final Duration QUIET = Duration.ofMillis(1500);

    protected final AndroidDriver driver;

    public BasePage(AndroidDriver driver) {
        this.driver = driver;
    }

    public WebDriverWait waitFor(Duration timeout) {
        return new WebDriverWait(driver, timeout);
    }

    public By byUiSelector(String selector) {
        return AppiumBy.androidUIAutomator("new UiSelector()." + selector);
    }

    public By button(int instance) {
        return byUiSelector("className(\"android.widget.Button\").instance(" + instance + ")");
    }

    public WebElement displayed(By by, Duration timeout) {
        return waitFor(timeout).until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    public boolean isShown(By by) {
        return !driver.findElements(by).isEmpty() && driver.findElement(by).isDisplayed();
    }

    /** Waits until the page source stops changing; screens with endless animation just carry on. */
    public void waitForScreenToSettle() {
        String[] last = {driver.getPageSource()};
        long[] stableSince = {System.currentTimeMillis()};
        try {
            new WebDriverWait(driver, DEFAULT_TIMEOUT).pollingEvery(Duration.ofMillis(500)).until(d -> {
                String now = d.getPageSource();
                if (!now.equals(last[0])) {
                    last[0] = now;
                    stableSince[0] = System.currentTimeMillis();
                    return false;
                }
                return System.currentTimeMillis() - stableSince[0] >= QUIET.toMillis();
            });
        } catch (TimeoutException ignored) {
            // The next explicit wait guards the step.
        }
    }

    public void clickWhenReady(By by, Duration timeout) {
        WebElement el = waitFor(timeout).until(ExpectedConditions.elementToBeClickable(by));
        el.click();
        waitForScreenToSettle();
    }

    public void clickWhenReady(By by) {
        clickWhenReady(by, DEFAULT_TIMEOUT);
    }

    public void typeWhenReady(By by, String value, Duration timeout) {
        WebElement el = displayed(by, timeout);
        el.sendKeys(value);
        waitForScreenToSettle();
    }

    public void clickButton(int instance, Duration timeout) {
        clickWhenReady(button(instance), timeout);
    }

    public void clickButton(int instance) {
        clickButton(instance, DEFAULT_TIMEOUT);
    }

    /** Optional OS dialog: a missing dialog must not fail the test. */
    public boolean allowIfPrompted(String resourceId, Duration timeout) {
        By by = AppiumBy.id(resourceId);
        try {
            WebElement el = waitFor(timeout).until(ExpectedConditions.visibilityOfElementLocated(by));
            el.click();
            waitForScreenToSettle();
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public boolean allowForegroundPermission() {
        return allowIfPrompted(
                "com.android.permissioncontroller:id/permission_allow_foreground_only_button", Duration.ofSeconds(5));
    }

    public boolean allowPermission() {
        return allowIfPrompted("com.android.permissioncontroller:id/permission_allow_button", Duration.ofSeconds(5));
    }

    protected <T> T until(Duration timeout, String message, Function<org.openqa.selenium.WebDriver, T> condition) {
        return waitFor(timeout).withMessage(message).until(condition);
    }
}
