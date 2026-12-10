package com.browserstack.demo.app.tests.ios;

import static org.testng.Assert.assertEquals;

import java.time.Duration;

import org.testng.annotations.Test;

import com.browserstack.demo.app.base.IosBaseTest;
import com.browserstack.demo.app.helpers.Env;
import com.browserstack.demo.app.pages.IosPage;

/** Happy-path BFSI journey: biometric sign-in -> OTP -> dashboard -> GPS-driven ATM search. */
public class IosFullFlowTest extends IosBaseTest {

    @Test(description = "iOS BFSI full flow: Face ID, OTP, dashboard and ATMs near the mocked location")
    public void bfsiFullFlow() {
        IosPage ios = new IosPage(driver);
        ios.clickWhenReady(ios.byLabel("BFSI, Banking & transfers"), Duration.ofSeconds(30));

        // Biometric step.
        ios.clickWhenReady(ios.byLabel("Sign in with Face ID"));
        ios.clickWhenReady(ios.byLabel("Pass"), Duration.ofSeconds(15));

        // OTP step.
        ios.displayed(ios.byLabel("Phone number")).sendKeys(Env.randomTenDigitNumber());
        ios.clickWhenReady(ios.byLabel("Send OTP"));
        ios.displayed(ios.byLabel("Digit 1 of 6"), Duration.ofSeconds(15));
        ios.enterOtpDigits(Env.get("IOS_OTP_VALUE", "123456"));

        String verified = ios.displayed(ios.byLabel("Verified successfully"), Duration.ofSeconds(15)).getText();
        assertEquals(verified, "Verified successfully");
        ios.clickWhenReady(ios.byLabel("Continue to app"));

        // Dashboard: account rows embed a changing balance, so anchor on the stable section header.
        ios.displayed(ios.byLabel("ACCOUNTS"), Duration.ofSeconds(20));

        // GPS step: mock Bengaluru, then the ATM search must be centred on it.
        driver.setLocation(new org.openqa.selenium.html5.Location(12.9716, 77.5946, 0));
        ios.clickWhenReady(ios.byLabel("Find ATMs near me"));
        ios.acceptAlertIfPresent("Allow While Using App");

        String near = ios.displayed(ios.byLabel("Showing ATMs near Bengaluru"), Duration.ofSeconds(30)).getText();
        assertEquals(near, "Showing ATMs near Bengaluru");
    }
}
