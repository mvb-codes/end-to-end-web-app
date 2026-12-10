package com.browserstack.demo.web.tests;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import java.time.Duration;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import com.browserstack.demo.web.BaseTest;
import com.browserstack.demo.web.Config;

/**
 * Requires enableAudioInjection + audioInjectionURL (config/audio-injection.yml, BROWSERSTACK_AUDIO_URL).
 * Android mic/camera permission pop-ups need the NATIVE_APP context:
 * https://www.browserstack.com/docs/automate/selenium/handle-permission-pop-ups
 */
public class AudioInjectionTest extends BaseTest {

    private void executor(String json) {
        ((JavascriptExecutor) driver).executeScript("browserstack_executor: " + json);
    }

    private void stopInjectedAudio() {
        try {
            executor("{\"action\":\"stopAudio\"}");
        } catch (WebDriverException e) {
            // The uploaded clip is only a few seconds long and may already have finished.
            if (!String.valueOf(e.getMessage()).contains("BROWSERSTACK_INVALID_ACTION_USED")) throw e;
        }
    }

    private void switchContext(String name) {
        ((JavascriptExecutor) driver).executeScript("mobile: setContext", Map.of("name", name));
    }

    private void acceptAndroidPermissionPopups() {
        switchContext("NATIVE_APP");
        try {
            // The mic flow often shows two Allow dialogs (Chrome + system).
            for (int i = 0; i < 2; i++) {
                try {
                    WebElement allow = new WebDriverWait(driver, Duration.ofSeconds(5)).until(
                            ExpectedConditions.presenceOfElementLocated(By.xpath(".//android.widget.Button["
                                    + "@text='While using the app' or @text='Only this time' or @text='Allow' "
                                    + "or @text='Allow this time' or @text='Allow This Time']")));
                    var whileUsing = driver.findElements(
                            By.xpath(".//android.widget.Button[@text='While using the app']"));
                    (whileUsing.isEmpty() ? allow : whileUsing.get(0)).click();
                } catch (org.openqa.selenium.TimeoutException e) {
                    break; // no more dialogs
                }
            }
        } finally {
            switchContext("CHROMIUM");
        }
    }

    @Test(description = "Audio injection: transcribe injected mic stream and verify playback")
    public void audioInjection() {
        driver.get(Config.pageUrl("audio.html"));
        waitFor(15).until(ExpectedConditions.titleContains("Audio"));

        assertEquals(driver.findElement(By.cssSelector("h1")).getText(), "Audio Record & Playback");
        assertEquals(driver.findElement(By.id("audio-status")).getText(), "Ready");

        String audioUrl = System.getenv("BROWSERSTACK_AUDIO_URL");
        assertTrue(audioUrl != null && !audioUrl.isEmpty(), "BROWSERSTACK_AUDIO_URL must be set");
        executor("{\"action\":\"injectAudio\", \"arguments\": {\"audioUrl\" : \"" + audioUrl + "\"}}");

        assertTrue(driver.findElement(By.id("transcript-section")).isDisplayed());

        driver.findElement(By.id("record-btn")).click();
        acceptAndroidPermissionPopups();

        WebElement badge = driver.findElement(By.id("stt-badge"));
        waitFor(20).until(ExpectedConditions.textToBePresentInElement(badge, "listening"));

        executor("{\"action\":\"startAudio\"}");

        WebElement transcript = driver.findElement(By.id("transcript-box"));
        waitFor(30).withMessage("Timed out waiting for a speech-to-text transcript").until(d -> {
            String b = badge.getText();
            if (b.equals("not supported") || b.startsWith("STT error")) {
                throw new AssertionError("Speech recognition failed: " + b);
            }
            String t = transcript.getText().trim();
            return !t.isEmpty() && !t.equals("Transcript will appear here...") && !t.equals("Listening...");
        });

        WebElement stopListening = driver.findElement(By.id("stop-btn"));
        assertTrue(stopListening.isEnabled());
        stopListening.click();
        waitFor(10).until(ExpectedConditions.textToBe(By.id("stt-badge"), "done"));
        stopInjectedAudio();

        driver.findElement(By.id("record-playback-btn")).click();
        acceptAndroidPermissionPopups();
        waitFor(20).until(ExpectedConditions.textToBe(By.id("audio-status"), "Recording..."));

        executor("{\"action\":\"startAudio\"}");

        WebElement stopBtn = waitFor(10).until(ExpectedConditions.elementToBeClickable(By.id("stop-btn")));
        assertTrue(stopBtn.isEnabled());
        stopBtn.click();

        waitFor(15).until(ExpectedConditions.textToBe(By.id("audio-status"), "Saved"));
        assertEquals(driver.findElement(By.id("audio-status")).getText(), "Saved");

        assertTrue(driver.findElement(By.id("play-btn")).isEnabled());
        stopInjectedAudio();
    }
}
