package com.browserstack.demo.app.tests.ios;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import java.time.Duration;

import org.testng.annotations.Test;

import com.browserstack.demo.app.base.IosBaseTest;
import com.browserstack.demo.app.pages.IosPage;

public class IosBiometricTest extends IosBaseTest {

    @Test(description = "iOS Biometric: pass the prompt and show the success result")
    public void biometricPass() {
        IosPage ios = new IosPage(driver);
        ios.openBiometric();

        assertTrue(ios.displayed(ios.byLabel("Run biometric authentication test")).isDisplayed());
        ios.runBiometricPass();

        String result = ios.displayed(ios.byLabel("Authentication succeeded."), Duration.ofSeconds(15)).getText();
        assertEquals(result, "Authentication succeeded.");
    }
}
