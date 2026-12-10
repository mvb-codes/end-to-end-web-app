package com.browserstack.demo.app.tests.android;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import java.time.Duration;

import org.testng.annotations.Test;

import com.browserstack.demo.app.base.AndroidBaseTest;
import com.browserstack.demo.app.helpers.BrowserStackHelper;
import com.browserstack.demo.app.pages.StandalonePage;

public class NetworkTest extends AndroidBaseTest {

    @Test(description = "Network: offline dialog appears after switching the session to no-network")
    public void offlineDialog() {
        StandalonePage standalone = new StandalonePage(driver);
        assertTrue(standalone.scrollToStandaloneCard().isDisplayed(), "Domain selector should load first");

        BrowserStackHelper.setNetworkProfile(driver, "no-network");
        try {
            standalone.displayed(standalone.byId("hook_network_offline_dialog"), Duration.ofSeconds(20));
            String title = standalone.displayed(standalone.textView("No network found"), Duration.ofSeconds(10)).getText();
            assertEquals(title, "No network found");
        } finally {
            BrowserStackHelper.setNetworkProfile(driver, "reset");
        }
    }
}
