package com.browserstack.demo.app.pages;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;

import com.browserstack.demo.app.helpers.BrowserStackHelper;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;

/**
 * "Standalone demo" lets each feature run without the BFSI onboarding.
 * All resource-ids below were read from the live app (com.demobank.app).
 */
public class StandalonePage extends BasePage {

    public StandalonePage(AndroidDriver driver) {
        super(driver);
    }

    public By byId(String id) {
        return byUiSelector("resourceId(\"" + id + "\")");
    }

    public By textView(String text) {
        return byUiSelector("text(\"" + text + "\")");
    }

    private void scrollDown() {
        driver.executeScript("mobile: scrollGesture", Map.of(
                "left", 200, "top", 800, "width", 600, "height", 1200, "direction", "down", "percent", 1.0));
    }

    /** The domain cards can sit below the fold on smaller screens: scroll until the Standalone card shows. */
    public WebElement scrollToStandaloneCard() {
        By card = byId("domain_card_standalone");
        for (int attempt = 0; attempt < 5; attempt++) {
            List<WebElement> found = driver.findElements(card);
            if (!found.isEmpty() && found.get(0).isDisplayed()) return found.get(0);
            scrollDown();
            waitForScreenToSettle();
        }
        return waitFor(Duration.ofSeconds(20)).withMessage(
                        "Expected the Standalone demo card (domain_card_standalone) after scrolling the domain list")
                .until(d -> {
                    List<WebElement> f = d.findElements(card);
                    return !f.isEmpty() && f.get(0).isDisplayed() ? f.get(0) : null;
                });
    }

    public void openStandalone() {
        scrollToStandaloneCard();
        clickWhenReady(byId("domain_card_standalone"), Duration.ofSeconds(20));
    }

    public void openFeature(String itemId) {
        openStandalone();
        clickWhenReady(byId(itemId));
    }

    // --- Image injection ---------------------------------------------------
    public void captureInjectedImage() {
        openFeature("standalone_item_image");
        BrowserStackHelper.injectCameraImage(driver, "dropbox-1-logo-png-transparent.png", "SampleMedia");
        clickWhenReady(textView("Open camera"));
        allowForegroundPermission();
        allowPermission();
        clickWhenReady(byId("hook_camera_capture"), Duration.ofSeconds(15));
    }

    // --- Video injection ---------------------------------------------------
    public void openVideoCamera() {
        openFeature("standalone_item_video");
        BrowserStackHelper.injectCameraVideo(driver, "sample-video.mp4", "SampleVideo");
        clickWhenReady(textView("Open video camera"));
        allowForegroundPermission();
        allowPermission();
    }

    /** The camera shows "Start Recording"; while recording it shows "● REC" and "Stop & Save". */
    public void recordInjectedVideo() {
        clickWhenReady(textView("Start Recording"), Duration.ofSeconds(15));
        // While recording the label carries a running counter ("● REC  8 s"), so match its start.
        By recIndicator = byUiSelector("textStartsWith(\"\u25cf REC\")");
        displayed(recIndicator, Duration.ofSeconds(10));
        // Let the injected video play into the recording: wait for the counter to advance past 3 s.
        waitFor(Duration.ofSeconds(30)).withMessage("Expected the recording counter to advance").until(d -> {
            List<WebElement> rec = d.findElements(recIndicator);
            if (rec.isEmpty()) return false;
            String t = rec.get(0).getText();
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d+)\\s*s").matcher(t);
            return m.find() && Integer.parseInt(m.group(1)) >= 3;
        });
        tapStopAndSave();
    }

    /**
     * "Stop & Save" is a non-clickable TextView drawn inside an unlabelled Button, so tapping the text does
     * nothing. Tap the Button whose bounds contain the label instead.
     */
    public void tapStopAndSave() {
        WebElement label = waitFor(Duration.ofSeconds(10))
                .withMessage("Expected the \"Stop & Save\" label while recording")
                .until(d -> {
                    List<WebElement> f = d.findElements(textView("Stop & Save"));
                    return !f.isEmpty() && f.get(0).isDisplayed() ? f.get(0) : null;
                });
        Rectangle l = label.getRect();
        int cx = l.x + l.width / 2;
        int cy = l.y + l.height / 2;

        for (WebElement button : driver.findElements(byUiSelector("className(\"android.widget.Button\")"))) {
            Rectangle r = button.getRect();
            if (cx >= r.x && cx <= r.x + r.width && cy >= r.y && cy <= r.y + r.height) {
                button.click();
                waitForScreenToSettle();
                return;
            }
        }
        // No button wraps the label: tap the label's own position.
        driver.executeScript("mobile: clickGesture", Map.of("x", cx, "y", cy));
        waitForScreenToSettle();
    }

    // --- Audio injection ---------------------------------------------------
    public void openAudio() {
        openFeature("standalone_item_audio");
    }

    /** Uploads the sample audio and injects it into the microphone. */
    public void injectSampleAudio() {
        BrowserStackHelper.injectAudio(driver, "audio_sample.mp3", "SampleAudio");
    }

    // --- File upload & download -------------------------------------------
    public void openFiles() {
        openFeature("standalone_item_files");
    }

    /** Pushes sample.pdf to the device, opens the app's file picker and selects it. */
    public void uploadSamplePdf() {
        BrowserStackHelper.pushFileToDevice(driver, "sample.pdf", "/sdcard/Download/sample.pdf");
        clickWhenReady(byId("hook_file_upload"));
        clickWhenReady(byUiSelector("text(\"sample.pdf\")"), Duration.ofSeconds(15));
    }

    public void downloadSamplePdf() {
        clickWhenReady(byId("hook_file_download"));
    }

    // --- Biometric -----------------------------------------------------------
    public void openBiometric() {
        openFeature("standalone_item_biometric");
    }

    public void runBiometricPrompt() {
        clickWhenReady(byId("hook_biometric_authorize"));
    }

    /** BrowserStack shows a "Do you want it to pass or fail?" dialog; PASS is android:id/button1. */
    public void choosePassOnBiometricDialog() {
        clickWhenReady(AppiumBy.id("android:id/button1"), Duration.ofSeconds(15));
    }

    // --- OTP -----------------------------------------------------------------
    /** The OTP test is below the fold of the Standalone list, so scroll before tapping it. */
    public void openOtp() {
        openStandalone();
        scrollDown();
        clickWhenReady(byId("standalone_item_otp"));
    }

    public void sendOtp(String phoneNumber) {
        By phone = AppiumBy.className("android.widget.EditText");
        displayed(phone, Duration.ofSeconds(15)).sendKeys(phoneNumber);
        clickWhenReady(textView("Send OTP"));
    }

    public void verifyOtp(String code) {
        By otpField = AppiumBy.className("android.widget.EditText");
        displayed(otpField, Duration.ofSeconds(15)).sendKeys(code);
        clickWhenReady(textView("Verify OTP"));
    }

    // --- IP geolocation / GPS ---------------------------------------------
    /** The GPS / IP geolocation item is below the fold, so scroll before tapping it (same as OTP). */
    public void openIpGeo() {
        openStandalone();
        scrollDown();
        clickWhenReady(byId("standalone_item_geo"));
        allowForegroundPermission();
    }

    public void refreshLocation() {
        clickWhenReady(byId("hook_location_fetch"));
    }

    /** True when the element is currently displayed; a missing element counts as not displayed. */
    public boolean isDisplayedNow(By by) {
        try {
            List<WebElement> f = driver.findElements(by);
            return !f.isEmpty() && f.get(0).isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }
}
