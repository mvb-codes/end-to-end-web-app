package com.browserstack.demo.web.tests;

import static org.testng.Assert.assertTrue;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.annotations.Test;

import com.browserstack.demo.web.BaseTest;
import com.browserstack.demo.web.Config;

/**
 * network.yml uses networkProfile: 4g-lte-advanced-good (25 Mbps down).
 * A loose band proves throttling without requiring an exact hit.
 */
public class NetworkSpeedTest extends BaseTest {
    private static final double MIN_MBPS = 5;
    private static final double MAX_MBPS = 35;

    @Test(description = "4g-lte-advanced-good: measured download speed stays within profile band")
    public void speedWithinProfileBand() {
        driver.get(Config.pageUrl("network-speed.html"));
        waitFor(15).until(ExpectedConditions.titleContains("Network Speed"));

        WebElement status = driver.findElement(By.id("speed-status"));
        // The page rejects a transfer that finishes in under 50 ms ("Transfer too fast to measure reliably"),
        // which happens when the network profile has not been applied yet. Re-run the measurement in that case;
        // any other page error fails the test immediately.
        for (int attempt = 1; attempt <= 3; attempt++) {
            driver.findElement(By.id("run-speed-test")).click();
            String finalText = waitFor(180).withMessage("Timed out waiting for speed test to complete").until(d -> {
                String text = status.getText();
                return ("Test complete".equals(text) || text.startsWith("Error:")) ? text : null;
            });
            if ("Test complete".equals(finalText)) {
                break;
            }
            if (!finalText.contains("too fast") || attempt == 3) {
                throw new AssertionError("Speed test failed on page: " + finalText);
            }
        }

        double speed = Double.parseDouble(driver.findElement(By.id("speed-result")).getText().replaceAll("[^0-9.]", ""));
        double latency = Double.parseDouble(driver.findElement(By.id("speed-latency")).getText().replaceAll("[^0-9.]", ""));

        assertTrue(speed >= MIN_MBPS && speed <= MAX_MBPS, "speed " + speed + " Mbps outside band");
        assertTrue(latency > 0 && latency < 5000, "latency " + latency + " ms outside band");
    }
}
