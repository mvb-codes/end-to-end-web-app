package com.browserstack.demo.app.tests.ios;

import static org.testng.Assert.assertEquals;

import java.time.Duration;

import org.testng.annotations.Test;

import com.browserstack.demo.app.base.IosBaseTest;
import com.browserstack.demo.app.helpers.BrowserStackHelper;
import com.browserstack.demo.app.pages.IosPage;

public class IosNetworkTest extends IosBaseTest {

    @Test(description = "iOS Network: offline alert and Offline status after switching to no-network")
    public void offlineAlertAndStatus() {
        IosPage ios = new IosPage(driver);
        ios.openNetwork();
        ios.displayed(ios.byLabel("Connected"));

        try {
            BrowserStackHelper.setNetworkProfile(driver, "no-network");

            String title = ios.displayed(ios.byLabel("You're Offline"), Duration.ofSeconds(30)).getText();
            assertEquals(title, "You're Offline");

            ios.clickWhenReady(ios.byLabel("OK"));
            String status = ios.displayed(ios.byLabel("Offline"), Duration.ofSeconds(15)).getText();
            assertEquals(status, "Offline");
        } finally {
            // Always restore connectivity.
            BrowserStackHelper.setNetworkProfile(driver, "reset");
        }
    }
}
