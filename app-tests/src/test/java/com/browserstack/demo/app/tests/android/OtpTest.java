package com.browserstack.demo.app.tests.android;

import static org.testng.Assert.assertTrue;

import java.time.Duration;

import org.openqa.selenium.By;
import org.testng.annotations.Test;

import com.browserstack.demo.app.base.AndroidBaseTest;
import com.browserstack.demo.app.helpers.Env;
import com.browserstack.demo.app.pages.StandalonePage;

public class OtpTest extends AndroidBaseTest {

    @Test(description = "OTP: send to a random 10-digit number and verify with the fixed code")
    public void sendAndVerifyOtp() {
        StandalonePage standalone = new StandalonePage(driver);
        String phone = Env.randomTenDigitNumber();

        standalone.openOtp();
        standalone.sendOtp(phone);

        By sentTo = standalone.byUiSelector("textContains(\"OTP sent via SMS\")");
        String sentText = standalone.displayed(sentTo, Duration.ofSeconds(15)).getText();
        assertTrue(sentText.contains(phone), "OTP confirmation should mention " + phone + " but was: " + sentText);

        standalone.verifyOtp(Env.otp());

        By verified = standalone.byUiSelector("textContains(\"OTP verified\")");
        assertTrue(standalone.displayed(verified, Duration.ofSeconds(15)).isDisplayed(),
                "The app should confirm the OTP was verified");
    }
}
