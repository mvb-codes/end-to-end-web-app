package com.browserstack.demo.app.tests.android;

import static org.testng.Assert.assertTrue;

import java.time.Duration;

import org.testng.annotations.Test;

import com.browserstack.demo.app.base.AndroidBaseTest;
import com.browserstack.demo.app.pages.StandalonePage;

public class ImageInjectionTest extends AndroidBaseTest {

    @Test(description = "Image injection: inject an image into the camera and capture it")
    public void captureInjectedImage() {
        StandalonePage standalone = new StandalonePage(driver);
        standalone.captureInjectedImage();

        assertTrue(standalone.displayed(standalone.textView("Captured photo"), Duration.ofSeconds(15)).isDisplayed(),
                "\"Captured photo\" label should be shown after capture");
    }
}
