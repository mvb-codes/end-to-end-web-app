package com.browserstack.demo.app.pages;

import java.time.Duration;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.NoAlertPresentException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.ios.IOSDriver;

/**
 * iOS NexusDemo page object. Labels were verified on a live iPhone session
 * (accessibility ids read from the XCUITest page source).
 */
public class IosPage {
    private static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(15);

    protected final IOSDriver driver;

    public IosPage(IOSDriver driver) {
        this.driver = driver;
    }

    public WebDriverWait waitFor(Duration timeout) {
        return new WebDriverWait(driver, timeout);
    }

    public By byLabel(String label) {
        return AppiumBy.accessibilityId(label);
    }

    public WebElement displayed(By by, Duration timeout) {
        return waitFor(timeout).until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    public WebElement displayed(By by) {
        return displayed(by, DEFAULT_TIMEOUT);
    }

    public boolean isDisplayedNow(By by) {
        var found = driver.findElements(by);
        return !found.isEmpty() && found.get(0).isDisplayed();
    }

    public void clickWhenReady(By by, Duration timeout) {
        waitFor(timeout).until(ExpectedConditions.elementToBeClickable(by)).click();
    }

    public void clickWhenReady(By by) {
        clickWhenReady(by, DEFAULT_TIMEOUT);
    }

    /** System alert (permission dialogs). A missing alert must not fail the test. */
    public boolean acceptAlertIfPresent(String button, Duration timeout) {
        try {
            waitFor(timeout).pollingEvery(Duration.ofMillis(500)).until(d -> {
                try {
                    d.switchTo().alert();
                    return true;
                } catch (NoAlertPresentException e) {
                    return false;
                }
            });
        } catch (TimeoutException e) {
            return false;
        }
        driver.executeScript("mobile: alert", Map.of("action", "accept", "buttonLabel", button));
        return true;
    }

    public boolean acceptAlertIfPresent(String button) {
        return acceptAlertIfPresent(button, Duration.ofSeconds(5));
    }

    // --- navigation ----------------------------------------------------------
    public void openStandalone() {
        clickWhenReady(byLabel("Standalone demo, Test features without the full flow"), Duration.ofSeconds(30));
    }

    public void openFeature(String listLabel) {
        openStandalone();
        By item = byLabel(listLabel);
        waitFor(DEFAULT_TIMEOUT).until(ExpectedConditions.presenceOfElementLocated(item));
        if (!driver.findElement(item).isDisplayed()) {
            driver.executeScript("mobile: scroll", Map.of("direction", "down", "name", listLabel));
        }
        clickWhenReady(item);
    }

    // --- image injection -----------------------------------------------------
    public By openImageInjection() {
        openFeature("1, Image injection, Camera still capture");
        By noImage = byLabel("No image selected");
        displayed(noImage);
        return noImage;
    }

    public void openImageCamera() {
        clickWhenReady(byLabel("Capture image with camera"));
        acceptAlertIfPresent("Allow");
    }

    /** The in-app camera exposes its shutter as accessibility id "camera_shutter"; tapping it returns to the screen. */
    public By shutter() {
        return byLabel("camera_shutter");
    }

    public void capturePhoto() {
        clickWhenReady(shutter(), Duration.ofSeconds(20));
    }

    // --- video injection -----------------------------------------------------
    public By openVideoInjection() {
        openFeature("3, Video injection, Record + play video");
        By noVideo = byLabel("No video selected");
        displayed(noVideo);
        return noVideo;
    }

    public void openVideoCamera() {
        clickWhenReady(byLabel("Record video with camera"));
        // Two consecutive permission prompts: Camera, then Microphone.
        acceptAlertIfPresent("Allow");
        acceptAlertIfPresent("Allow");
    }

    // --- biometric -----------------------------------------------------------
    public void openBiometric() {
        openFeature("2, Biometric test, Fingerprint / face prompt");
    }

    public void runBiometricPass() {
        clickWhenReady(byLabel("Run biometric authentication test"));
        clickWhenReady(byLabel("Pass"), Duration.ofSeconds(15));
    }

    // --- file download -------------------------------------------------------
    public void openFiles() {
        openFeature("4, File upload & download, Document pick + share");
    }

    // --- network -------------------------------------------------------------
    public void openNetwork() {
        openFeature("7, Network test, Connection status");
    }

    // --- GPS -----------------------------------------------------------------
    public void openGps() {
        openFeature("8, GPS test, Device GPS + reverse geocode");
    }

    public void fetchGpsLocation() {
        clickWhenReady(byLabel("Get GPS location"));
        acceptAlertIfPresent("Allow While Using App");
    }

    // --- OTP (standalone screen) --------------------------------------------
    public void openOtp() {
        openFeature("9, OTP test, Send + verify code");
    }

    public void enterOtpDigits(String digits) {
        for (int i = 1; i <= digits.length(); i++) {
            By fieldBy = byLabel("Digit " + i + " of 6");
            String digit = String.valueOf(digits.charAt(i - 1));
            displayed(fieldBy).sendKeys(digit);
            // The row re-renders after each digit: wait for the typed value before the next field.
            waitFor(DEFAULT_TIMEOUT).until(d -> digit.equals(d.findElement(fieldBy).getAttribute("value")));
        }
    }

    /** Resend timer (30s) must not be what we wait on: the result label replaces the "Verify OTP" button. */
    public void submitOtpIfNeeded() {
        By verify = byLabel("Verify OTP");
        if (isDisplayedNow(verify)) {
            clickWhenReady(verify);
        }
    }
}
