package com.browserstack.demo.app.tests.android;

import org.testng.annotations.Test;

import com.browserstack.demo.app.base.AndroidBaseTest;
import com.browserstack.demo.app.helpers.BrowserStackHelper;
import com.browserstack.demo.app.pages.OnboardingPage;

/** Complete BFSI onboarding flow. */
public class FullFlowTest extends AndroidBaseTest {

    @Test(description = "NexusDemo BFSI full flow: onboarding, KYC, OTP, journey, GPS and no-network")
    public void bfsiFullFlow() {
        OnboardingPage onboarding = new OnboardingPage(driver);
        onboarding.selectBfsiDomain();
        onboarding.register();
        onboarding.captureProfilePhoto();
        onboarding.uploadKycDocument();
        onboarding.enterPhoneNumber();
        onboarding.verifyOtp();
        onboarding.completeBfsiJourney();

        driver.setLocation(new org.openqa.selenium.html5.Location(12.9716, 77.5946, 0));
        onboarding.clickButton(0);

        // The flow ends by switching the session to no-network. The app has no stable UI to assert
        // while offline, so the step passes when BrowserStack accepts the profile change
        // (setNetworkProfile throws on any non-2xx response).
        BrowserStackHelper.setNetworkProfile(driver, "no-network");
    }
}
