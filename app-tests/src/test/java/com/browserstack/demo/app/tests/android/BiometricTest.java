package com.browserstack.demo.app.tests.android;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.annotations.Test;

import com.browserstack.demo.app.base.AndroidBaseTest;
import com.browserstack.demo.app.pages.StandalonePage;

import io.appium.java_client.AppiumBy;

public class BiometricTest extends AndroidBaseTest {

    @Test(description = "Biometric: run the prompt and pass it from the BrowserStack dialog")
    public void biometricPass() {
        StandalonePage standalone = new StandalonePage(driver);
        standalone.openBiometric();

        String status = standalone.displayed(standalone.byId("hook_biometric_prompt"), Duration.ofSeconds(10)).getText();
        assertEquals(status, "Tap to run the biometric prompt.");
        assertTrue(standalone.displayed(standalone.byId("hook_biometric_authorize"), Duration.ofSeconds(10)).isDisplayed());

        standalone.runBiometricPrompt();

        By message = AppiumBy.id("android:id/message");
        String dialogText = standalone.displayed(message, Duration.ofSeconds(15)).getText();
        assertTrue(dialogText.contains("pass or fail"), "Dialog should ask pass or fail but was: " + dialogText);

        standalone.choosePassOnBiometricDialog();
        standalone.waitFor(Duration.ofSeconds(15))
                .withMessage("Biometric dialog should close after choosing PASS")
                .until(ExpectedConditions.invisibilityOfElementLocated(message));
    }
}
