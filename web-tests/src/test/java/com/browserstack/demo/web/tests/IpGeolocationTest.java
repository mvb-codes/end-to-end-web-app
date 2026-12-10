package com.browserstack.demo.web.tests;

import static org.testng.Assert.assertFalse;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.annotations.Test;

import com.browserstack.demo.web.BaseTest;
import com.browserstack.demo.web.Config;

public class IpGeolocationTest extends BaseTest {

    @Test(description = "Fetch My Location: displays IP geolocation results")
    public void fetchMyLocation() {
        driver.get(Config.pageUrl("ip-geolocation.html"));
        WebElement fetch = visible(By.id("fetch-ip-geo"), 10);

        // The page calls the rate-limited ipapi.co API. When it answers with an error the page shows
        // #geo-error instead of #geo-results, so retry the fetch a few times before failing.
        for (int attempt = 1; attempt <= 3; attempt++) {
            fetch.click();
            waitFor(15).until(d -> d.findElement(By.id("geo-results")).isDisplayed()
                    || d.findElement(By.id("geo-error")).isDisplayed());
            if (driver.findElement(By.id("geo-results")).isDisplayed()) {
                break;
            }
        }
        waitFor(5).until(ExpectedConditions.visibilityOfElementLocated(By.id("geo-results")));

        assertFalse(driver.findElement(By.id("ip-address")).getText().isEmpty(), "IP address should be populated");
        assertFalse(driver.findElement(By.id("ip-country")).getText().isEmpty(), "country should be populated");
    }
}
