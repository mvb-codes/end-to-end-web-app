package com.browserstack.demo.app.pages;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;

import com.browserstack.demo.app.helpers.BrowserStackHelper;
import com.browserstack.demo.app.helpers.Env;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;

/** BFSI onboarding flow of the NexusDemo app. Locators are taken from the recorded flow. */
public class OnboardingPage extends BasePage {
    private static final String KYC_DEVICE_PATH = "/sdcard/Download/sample.pdf";

    public OnboardingPage(AndroidDriver driver) {
        super(driver);
    }

    private By byId(String id) {
        return byUiSelector("resourceId(\"" + id + "\")");
    }

    public void selectBfsiDomain() {
        clickWhenReady(byId("domain_card_bfsi"), Duration.ofSeconds(15));
    }

    public void register() {
        typeWhenReady(byId("register_input_name"), Env.registerName(), DEFAULT_TIMEOUT);
        typeWhenReady(byId("register_input_email"), Env.registerEmail(), DEFAULT_TIMEOUT);
        typeWhenReady(byId("register_input_password"), Env.registerPassword(), DEFAULT_TIMEOUT);
        clickButton(0);
    }

    /** Image injection: inject the image into the camera feed, then capture it. */
    public void captureProfilePhoto() {
        BrowserStackHelper.injectCameraImage(driver, "dropbox-1-logo-png-transparent.png", "SampleMedia");
        clickButton(0, Duration.ofSeconds(15));
        allowForegroundPermission();
        allowPermission();
        clickButton(0, Duration.ofSeconds(15));
    }

    /** File upload: push the PDF to the device and pick it in the system document picker. */
    public void uploadKycDocument() {
        BrowserStackHelper.pushFileToDevice(driver, "sample.pdf", KYC_DEVICE_PATH);
        clickButton(2);
        clickButton(0);
        clickWhenReady(AppiumBy.accessibilityId("Show roots"));
        clickWhenReady(byUiSelector("className(\"android.widget.LinearLayout\").instance(17)"));

        By thumb = AppiumBy.id("com.google.android.documentsui:id/icon_thumb");
        try {
            displayed(thumb, Duration.ofSeconds(10)).click();
        } catch (TimeoutException e) {
            // Fall back to the first row.
            clickWhenReady(byUiSelector("className(\"android.widget.RelativeLayout\").instance(0)"));
        }

        clickWhenReady(AppiumBy.id("com.google.android.documentsui:id/action_menu_select"));
        clickButton(1);
    }

    public void enterPhoneNumber() {
        typeWhenReady(AppiumBy.className("android.widget.EditText"), Env.phoneNumber(), Duration.ofSeconds(15));
        clickButton(0);
        allowPermission();
    }

    public void verifyOtp() {
        typeWhenReady(AppiumBy.className("android.widget.EditText"), Env.otp(), Duration.ofSeconds(15));
        clickButton(0);
        allowForegroundPermission();
    }

    /** Remaining BFSI steps of the recorded flow, up to the GPS screen. */
    public void completeBfsiJourney() {
        clickButton(4);
        clickButton(0);
        clickWhenReady(AppiumBy.id("android:id/button1"));
        clickButton(1);
        clickButton(1);
        typeWhenReady(AppiumBy.className("android.widget.EditText"), "10", DEFAULT_TIMEOUT);
        clickButton(0);
        clickButton(1);
        pressBackAndWaitForChange();
        pressBackAndWaitForChange();
        pressBackAndWaitForChange();
        clickButton(3);
    }

    /** Android BACK that only returns once the screen has actually changed. */
    public void pressBackAndWaitForChange() {
        String before = driver.getPageSource();
        try {
            driver.executeScript("mobile: pressKey", Map.of("keycode", 4));
        } catch (RuntimeException e) {
            driver.navigate().back();
        }
        waitFor(Duration.ofSeconds(10)).withMessage("Screen did not change after pressing Android BACK")
                .until(d -> !d.getPageSource().equals(before));
        waitForScreenToSettle();
    }

    public List<WebElement> all(By by) {
        return driver.findElements(by);
    }
}
