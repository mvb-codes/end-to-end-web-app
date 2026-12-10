package com.browserstack.demo.app.tests.ios;

import static org.testng.Assert.assertEquals;

import java.time.Duration;

import org.testng.annotations.Test;

import com.browserstack.demo.app.base.IosBaseTest;
import com.browserstack.demo.app.helpers.Env;
import com.browserstack.demo.app.pages.IosPage;

public class IosOtpTest extends IosBaseTest {
    /** The app runs without Twilio ("enter any 6 digits to demo"), so any 6 digits verify. */
    private static final String OTP_CODE = Env.get("IOS_OTP_VALUE", "123456");

    @Test(description = "iOS OTP: send to a random 10-digit number and verify any 6 digits")
    public void sendAndVerifyOtp() {
        IosPage ios = new IosPage(driver);
        ios.openOtp();

        ios.displayed(ios.byLabel("Phone number")).sendKeys(Env.randomTenDigitNumber());
        ios.clickWhenReady(ios.byLabel("Send OTP"));

        ios.displayed(ios.byLabel("Digit 1 of 6"), Duration.ofSeconds(15));
        ios.enterOtpDigits(OTP_CODE);
        ios.submitOtpIfNeeded();

        String verified = ios.displayed(ios.byLabel("Verified successfully"), Duration.ofSeconds(20)).getText();
        assertEquals(verified, "Verified successfully");
    }
}
