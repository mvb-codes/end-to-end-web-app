package com.browserstack.demo.web.tests;

import static org.testng.Assert.assertNotNull;

import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.annotations.Test;

import com.browserstack.demo.web.BaseTest;

/**
 * Apple Pay button clicks often fail in the Safari webview on iOS. BrowserStack recommends switching
 * to NATIVE_APP and clicking by accessibility name:
 * https://www.browserstack.com/docs/automate/selenium/apple-pay
 * (locators below are carried over unchanged from the original apple-pay.test.js)
 */
public class ApplePayTest extends BaseTest {

    @Test(description = "Apple Pay full flow: trigger sheet, fill details, confirm payment")
    public void applePayFullFlow() {
        driver.get("https://applepaydemo.apple.com");
        waitFor(15).until(ExpectedConditions.titleContains("Apple Pay"));

        // Click via NATIVE_APP: web clicks / coordinate taps often miss the button.
        switchContext("NATIVE_APP");
        WebElement applePayBtn = waitFor(15)
                .until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[@name='Apple Pay']")));
        assertNotNull(applePayBtn, "Apple Pay button should be present in the native context");
        applePayBtn.click();

        // Confirm the payment using the BrowserStack executor (waits for the native sheet server-side).
        ((JavascriptExecutor) driver).executeScript(
                "browserstack_executor: {\"action\":\"applePay\", \"arguments\": {\"confirmPayment\": \"true\"}}");

        // Enter the device passcode to complete the payment (BrowserStack Apple Pay docs).
        driver.switchTo().activeElement().sendKeys("123456");
    }

    private void switchContext(String name) {
        ((JavascriptExecutor) driver).executeScript("mobile: setContext", Map.of("name", name));
    }
}
