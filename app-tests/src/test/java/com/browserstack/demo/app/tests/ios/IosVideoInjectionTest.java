package com.browserstack.demo.app.tests.ios;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.time.Duration;

import org.openqa.selenium.WebElement;
import org.testng.annotations.Test;

import com.browserstack.demo.app.base.IosBaseTest;
import com.browserstack.demo.app.helpers.BrowserStackHelper;
import com.browserstack.demo.app.pages.IosPage;

public class IosVideoInjectionTest extends IosBaseTest {

    @Test(description = "iOS Video injection: record the injected sample video and show the selected video")
    public void recordInjectedVideo() {
        IosPage ios = new IosPage(driver);
        assertTrue(ios.displayed(ios.openVideoInjection()).isDisplayed(), "Should start with \"No video selected\"");

        BrowserStackHelper.injectCameraVideo(driver, "sample-video.mp4", "SampleVideo");
        ios.openVideoCamera();

        // The shutter keeps the accessibility id "VideoCapture" while its label flips between
        // "Record Video" and "Stop Recording Video".
        WebElement shutter = ios.displayed(ios.byLabel("VideoCapture"), Duration.ofSeconds(15));
        shutter.click();
        ios.waitFor(Duration.ofSeconds(10))
                .withMessage("Shutter label should become \"Stop Recording Video\"")
                .until(d -> "Stop Recording Video".equals(shutter.getAttribute("label")));

        // The "00:00:00" timer label must disappear once the injected clip is recording.
        ios.waitFor(Duration.ofSeconds(15))
                .withMessage("Recording timer should advance past 00:00:00")
                .until(d -> !ios.isDisplayedNow(ios.byLabel("00:00:00")));
        shutter.click();

        // The "Use Video" button has the accessibility id "Done".
        ios.clickWhenReady(ios.byLabel("Done"), Duration.ofSeconds(20));

        assertTrue(ios.displayed(ios.byLabel("Clear selected video"), Duration.ofSeconds(30)).isDisplayed());
        assertFalse(ios.isDisplayedNow(ios.byLabel("No video selected")),
                "\"No video selected\" placeholder should be gone");
    }
}
