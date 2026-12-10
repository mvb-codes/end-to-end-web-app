package com.browserstack.demo.app.tests.android;

import static org.testng.Assert.assertTrue;

import java.time.Duration;

import org.openqa.selenium.By;
import org.testng.annotations.Test;

import com.browserstack.demo.app.base.AndroidBaseTest;
import com.browserstack.demo.app.pages.StandalonePage;

/** Needs enableAudioInjection (config/android-audio-injection.yml). */
public class AudioInjectionTest extends AndroidBaseTest {

    @Test(description = "Audio injection: inject audio_sample.mp3 into the microphone and record it")
    public void recordInjectedAudio() {
        StandalonePage standalone = new StandalonePage(driver);
        standalone.openAudio();
        standalone.injectSampleAudio();

        // Start recording.
        standalone.clickButton(0);

        // Let the injected clip play into the recording: wait for the recording UI to be stable.
        standalone.waitForScreenToSettle();

        // Stop recording.
        standalone.clickButton(0);

        By status = standalone.textView("Recorded. Injected audio should play back.");
        assertTrue(standalone.displayed(status, Duration.ofSeconds(20)).isDisplayed(),
                "Status \"Recorded. Injected audio should play back.\" should show after the recording ends");
    }
}
