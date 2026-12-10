package com.browserstack.demo.app.tests.android;

import static org.testng.Assert.assertFalse;

import java.time.Duration;

import org.openqa.selenium.By;
import org.testng.annotations.Test;

import com.browserstack.demo.app.base.AndroidBaseTest;
import com.browserstack.demo.app.pages.StandalonePage;

public class GpsTest extends AndroidBaseTest {

    @Test(description = "GPS: Device GPS line reflects the mocked location, not the default Atlanta one")
    public void mockedLocationIsShown() {
        StandalonePage standalone = new StandalonePage(driver);
        standalone.openIpGeo();

        standalone.displayed(standalone.byId("hook_geo_ip_status"), Duration.ofSeconds(15));

        driver.setLocation(new org.openqa.selenium.html5.Location(12.9716, 77.5946, 0));
        standalone.refreshLocation();

        By gpsLine = standalone.byUiSelector("textStartsWith(\"GPS On\")");
        standalone.displayed(gpsLine, Duration.ofSeconds(20));
        standalone.waitFor(Duration.ofSeconds(20))
                .withMessage("Device GPS line still shows Atlanta after mocking Bengaluru and refreshing")
                .until(d -> !d.findElement(gpsLine).getText().contains("Atlanta"));
        assertFalse(driver.findElement(gpsLine).getText().contains("Atlanta"),
                "Device GPS line should reflect the mocked location");
    }
}
