package com.browserstack.demo.web.tests;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.util.regex.Pattern;

import org.openqa.selenium.By;
import org.testng.annotations.Test;

import com.browserstack.demo.web.BaseTest;
import com.browserstack.demo.web.Config;

public class TimezoneTest extends BaseTest {
    private static final String URL = Config.pageUrl("locale.html");

    @Test(description = "Timezone info: device timezone and UTC offset are displayed")
    public void timezoneInfo() {
        driver.get(URL);
        String timezone = visible(By.id("device-timezone"), 10).getText();
        assertFalse(timezone.isEmpty(), "timezone should be populated");

        String offset = driver.findElement(By.id("device-offset")).getText();
        assertTrue(Pattern.compile("UTC", Pattern.CASE_INSENSITIVE).matcher(offset).find(),
                "offset should mention UTC but was: " + offset);
    }

    @Test(description = "Language info: device language, locale and time are displayed")
    public void languageInfo() {
        driver.get(URL);
        String language = visible(By.id("device-language"), 10).getText();
        assertFalse(language.isEmpty(), "language should be populated");
        assertFalse(driver.findElement(By.id("device-locale")).getText().isEmpty(), "locale should be populated");

        String time = driver.findElement(By.id("device-time")).getText();
        assertTrue(Pattern.compile("\\d{1,2}:\\d{2}").matcher(time).find(), "time should look like HH:MM: " + time);
    }
}
