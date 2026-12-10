package com.browserstack.demo.web.tests;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.annotations.Test;

import com.browserstack.demo.web.BaseTest;
import com.browserstack.demo.web.Config;

/** Requires cameraInjection + cameraInjectionUrl (config/camera-injection.yml). */
public class CameraInjectionTest extends BaseTest {

    @Test(description = "Camera injection: inject video stream and verify live camera feed activates")
    public void cameraInjection() {
        driver.get(Config.pageUrl("camera.html"));
        waitFor(15).until(ExpectedConditions.titleContains("Camera"));

        assertEquals(driver.findElement(By.cssSelector("h1")).getText(), "Camera + QR/Barcode Scanning");
        assertEquals(driver.findElement(By.id("scan-badge")).getText(), "Idle");

        driver.findElement(By.id("start-camera-btn")).click();

        waitFor(20).until(ExpectedConditions.textMatches(By.id("scan-badge"),
                java.util.regex.Pattern.compile("Scanning\\.\\.\\.|Decoded")));
        String active = driver.findElement(By.id("scan-badge")).getText();
        assertTrue(active.matches("Scanning\\.\\.\\.|Decoded"), "Unexpected badge: " + active);

        assertTrue(driver.findElement(By.id("stop-camera-btn")).isEnabled(), "Stop button should be enabled");
        driver.findElement(By.id("stop-camera-btn")).click();

        waitFor(10).until(ExpectedConditions.textToBe(By.id("scan-badge"), "Idle"));
        assertEquals(driver.findElement(By.id("scan-badge")).getText(), "Idle");
    }
}
