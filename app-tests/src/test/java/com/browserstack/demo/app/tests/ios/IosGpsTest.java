package com.browserstack.demo.app.tests.ios;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import java.time.Duration;

import org.openqa.selenium.By;
import org.testng.annotations.Test;

import com.browserstack.demo.app.base.IosBaseTest;
import com.browserstack.demo.app.pages.IosPage;

import io.appium.java_client.AppiumBy;

public class IosGpsTest extends IosBaseTest {

    @Test(description = "iOS GPS: mocked Bengaluru coordinates show after fetching the GPS location")
    public void mockedLocationShown() {
        IosPage ios = new IosPage(driver);
        ios.openGps();
        ios.fetchGpsLocation();

        // The first fetch can race the permission prompt; set the location, then fetch again.
        driver.setLocation(new org.openqa.selenium.html5.Location(12.9716, 77.5946, 0));
        ios.clickWhenReady(ios.byLabel("Get GPS location"));

        String lat = ios.displayed(ios.byLabel("12.971600°"), Duration.ofSeconds(30)).getText();
        assertEquals(lat, "12.971600°");
        assertTrue(ios.displayed(ios.byLabel("77.594600°")).isDisplayed(), "Longitude should equal the mocked 77.5946");

        By address = AppiumBy.iOSNsPredicateString("label CONTAINS \"Bengaluru\"");
        assertTrue(ios.displayed(address).isDisplayed(), "Reverse-geocoded address should be in Bengaluru");
    }
}
