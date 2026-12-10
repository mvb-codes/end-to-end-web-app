package com.browserstack.demo.app.tests.ios;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.time.Duration;

import org.testng.annotations.Test;

import com.browserstack.demo.app.base.IosBaseTest;
import com.browserstack.demo.app.helpers.BrowserStackHelper;
import com.browserstack.demo.app.pages.IosPage;

public class IosImageInjectionTest extends IosBaseTest {

    @Test(description = "iOS Image injection: capture the injected logo and return to the Image Injection screen")
    public void captureInjectedImage() {
        IosPage ios = new IosPage(driver);
        org.openqa.selenium.By noImage = ios.openImageInjection();
        assertTrue(ios.displayed(noImage).isDisplayed(), "Should start with \"No image selected\"");

        BrowserStackHelper.injectCameraImage(driver, "dropbox-1-logo-png-transparent.png", "SampleMedia");
        ios.openImageCamera();

        assertTrue(ios.displayed(ios.shutter(), Duration.ofSeconds(20)).isDisplayed(),
                "Camera shutter should be shown");
        ios.capturePhoto();

        assertTrue(ios.displayed(ios.byLabel("Clear selected image"), Duration.ofSeconds(20)).isDisplayed(),
                "Captured image should be shown with a Clear button");
        ios.waitFor(Duration.ofSeconds(10)).until(d -> !ios.isDisplayedNow(ios.shutter()));
        assertFalse(ios.isDisplayedNow(ios.shutter()), "Camera should be closed");
        assertFalse(ios.isDisplayedNow(noImage), "\"No image selected\" should be gone");
    }
}
