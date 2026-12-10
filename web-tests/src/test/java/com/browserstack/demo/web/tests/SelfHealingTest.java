package com.browserstack.demo.web.tests;

import static org.testng.Assert.assertTrue;

import java.util.regex.Pattern;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.annotations.Test;

import com.browserstack.demo.web.BaseTest;
import com.browserstack.demo.web.Config;

/**
 * Always uses the Mode X locators (#username, #password, #login-btn). In Mode Y those ids are
 * renamed; BrowserStack Self-Heal (selfHeal: true in config/self-healing.yml) recovers the elements.
 */
public class SelfHealingTest extends BaseTest {
    private static final String URL = Config.pageUrl("self-healing.html");

    private void loginWithModeXSelectors() {
        driver.findElement(By.cssSelector("#username")).sendKeys("demo-user");
        driver.findElement(By.cssSelector("#password")).sendKeys("demo-pass");
        driver.findElement(By.cssSelector("#login-btn")).click();

        WebElement result = waitFor(10).until(
                ExpectedConditions.presenceOfElementLocated(By.cssSelector("#login-result")));
        waitFor(10).until(ExpectedConditions.textMatches(By.cssSelector("#login-result"),
                Pattern.compile("Login successful")));
        assertTrue(result.getText().contains("Login successful"));
    }

    // Baseline run: registers element context for the Self-Heal agent.
    @Test(description = "Mode X: login succeeds with stable id selectors")
    public void modeX() {
        driver.get(URL);
        waitFor(15).until(ExpectedConditions.titleContains("Self-Healing"));
        loginWithModeXSelectors();
    }

    // Same locators after the DOM refactor: Self-Heal recovers the renamed ids.
    @Test(description = "Mode Y: same id selectors heal after mode toggle")
    public void modeY() {
        driver.get(URL);
        waitFor(15).until(ExpectedConditions.titleContains("Self-Healing"));

        WebElement toggle = driver.findElement(By.cssSelector("#mode-toggle"));
        toggle.click();
        waitFor(5).until(ExpectedConditions.textToBePresentInElement(toggle, "Switch to Mode X"));

        loginWithModeXSelectors();
    }
}
