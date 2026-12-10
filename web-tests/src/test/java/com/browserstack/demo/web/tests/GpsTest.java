package com.browserstack.demo.web.tests;

import static org.testng.Assert.assertFalse;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.annotations.Test;

import com.browserstack.demo.web.BaseTest;
import com.browserstack.demo.web.Config;

public class GpsTest extends BaseTest {

    @Test(description = "Get My GPS Location: GPS results appear after mocking the Geolocation API")
    public void gpsResultsAppear() {
        driver.get(Config.pageUrl("gps.html"));
        visible(By.id("get-gps-btn"), 10);

        // Mock the Geolocation API so the page receives coordinates without a real permission grant.
        ((JavascriptExecutor) driver).executeScript(
                "navigator.geolocation.getCurrentPosition = function(success) {"
                        + " success({ coords: { latitude: 37.7749, longitude: -122.4194, accuracy: 10 } }); };");

        driver.findElement(By.id("get-gps-btn")).click();
        waitFor(10).until(ExpectedConditions.visibilityOfElementLocated(By.id("gps-results")));

        assertFalse(driver.findElement(By.id("gps-lat")).getText().isEmpty(), "latitude should be populated");
        assertFalse(driver.findElement(By.id("gps-lng")).getText().isEmpty(), "longitude should be populated");
    }
}
