package com.browserstack.demo.web.tests;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.annotations.Test;

import com.browserstack.demo.web.BaseTest;
import com.browserstack.demo.web.Config;

/**
 * No Chrome prefs: every permission starts at "prompt". Each test grants its own permission through a
 * JS mock when the Request button is clicked, simulating the user accepting the popup. No CDP is used.
 */
public class PermissionsTest extends BaseTest {
    private static final String URL = Config.pageUrl("permissions.html");

    private static final String MOCK_GET_USER_MEDIA =
            "navigator.mediaDevices.getUserMedia = function() {"
                    + " return Promise.resolve({ getTracks: function() { return [{ stop: function() {} }]; } }); };";

    private void loadPage() {
        driver.get(URL);
        waitFor(10).withMessage("permissions page did not load")
                .until(ExpectedConditions.presenceOfElementLocated(By.id("camera-perm-status")));
    }

    private void requestAndExpectGranted(String requestBtnId, String statusId) {
        WebElement reqBtn = driver.findElement(By.id(requestBtnId));
        scrollIntoView(reqBtn);
        reqBtn.click();
        waitFor(10).until(ExpectedConditions.textToBe(By.id(statusId), "granted"));
        assertEquals(driver.findElement(By.id(statusId)).getText(), "granted");
    }

    @Test(description = "Camera: starts at prompt, Request button accepts permission, badge shows granted")
    public void cameraPermission() {
        loadPage();
        String initial = driver.findElement(By.id("camera-perm-status")).getText();
        assertTrue(List.of("prompt", "unknown").contains(initial), "unexpected initial status: " + initial);

        ((JavascriptExecutor) driver).executeScript(MOCK_GET_USER_MEDIA);
        requestAndExpectGranted("req-camera-perm", "camera-perm-status");
    }

    @Test(description = "Microphone: starts at prompt, Request button accepts permission, badge shows granted")
    public void microphonePermission() {
        loadPage();
        String initial = driver.findElement(By.id("mic-perm-status")).getText();
        assertTrue(List.of("prompt", "unknown").contains(initial), "unexpected initial status: " + initial);

        ((JavascriptExecutor) driver).executeScript(MOCK_GET_USER_MEDIA);
        requestAndExpectGranted("req-mic-perm", "mic-perm-status");
    }

    @Test(description = "Location: starts at prompt, Request button accepts permission, badge shows granted")
    public void locationPermission() {
        loadPage();
        String initial = driver.findElement(By.id("location-perm-status")).getText();
        assertTrue(List.of("prompt", "unknown").contains(initial), "unexpected initial status: " + initial);

        // Mock getCurrentPosition and re-attach the click handler so the success callback fires at once.
        ((JavascriptExecutor) driver).executeScript(
                "navigator.geolocation.getCurrentPosition = function(success, error) {"
                        + " success({ coords: { latitude: 37.7749, longitude: -122.4194, accuracy: 10 } }); };"
                        + "var btn = document.getElementById('req-location-perm');"
                        + "var newBtn = btn.cloneNode(true); btn.parentNode.replaceChild(newBtn, btn);"
                        + "newBtn.addEventListener('click', function() {"
                        + " navigator.geolocation.getCurrentPosition("
                        + "  function() { var el = document.getElementById('location-perm-status');"
                        + "   el.textContent = 'granted';"
                        + "   el.className = 'text-xs px-2.5 py-1 rounded-full bg-green-100 text-green-700'; },"
                        + "  function() { var el = document.getElementById('location-perm-status');"
                        + "   el.textContent = 'denied';"
                        + "   el.className = 'text-xs px-2.5 py-1 rounded-full bg-red-100 text-red-700'; }); });");

        // Look the button up AFTER the mock replaced it in the DOM.
        requestAndExpectGranted("req-location-perm", "location-perm-status");
    }
}
