package com.browserstack.demo.app.base;

import java.net.MalformedURLException;
import java.net.URI;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;

/**
 * Base class for Android tests. The BrowserStack Java SDK (attached as a Java agent) replaces the
 * local capabilities/hub URL with the platform, app and bstack:options from config/android.yml.
 */
public abstract class AndroidBaseTest {
    protected AndroidDriver driver;

    @BeforeMethod(alwaysRun = true)
    public void setUp() throws MalformedURLException {
        // Placeholders only: the SDK overrides hub URL, device and app from browserstack.yml.
        driver = new AndroidDriver(URI.create("http://localhost:4723").toURL(), new UiAutomator2Options());
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
