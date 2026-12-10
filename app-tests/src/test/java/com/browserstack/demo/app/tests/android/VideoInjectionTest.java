package com.browserstack.demo.app.tests.android;

import static org.testng.Assert.assertFalse;

import java.time.Duration;

import org.testng.annotations.Test;

import com.browserstack.demo.app.base.AndroidBaseTest;
import com.browserstack.demo.app.pages.StandalonePage;

public class VideoInjectionTest extends AndroidBaseTest {

    @Test(description = "Video injection: record the injected sample video and show the saved video")
    public void recordInjectedVideo() {
        StandalonePage standalone = new StandalonePage(driver);
        standalone.openVideoCamera();
        standalone.recordInjectedVideo();

        standalone.displayed(standalone.textView("Video injection"), Duration.ofSeconds(30));
        assertFalse(standalone.isDisplayedNow(standalone.textView("Video capture failed")),
                "App should not report \"Video capture failed\"");
        assertFalse(standalone.isDisplayedNow(standalone.textView("No file selected")),
                "App should show the recorded video instead of \"No file selected\"");
    }
}
