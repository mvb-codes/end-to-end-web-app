package com.browserstack.demo.app.base;

import java.net.MalformedURLException;
import java.net.URI;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;

/** Base class for iOS tests; the BrowserStack SDK supplies the device and app from config/ios.yml. */
public abstract class IosBaseTest {
    protected IOSDriver driver;

    @BeforeMethod(alwaysRun = true)
    public void setUp() throws MalformedURLException {
        driver = new IOSDriver(URI.create("http://localhost:4723").toURL(), new XCUITestOptions());
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
