package com.browserstack.demo.web.tests;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.testng.annotations.Test;

import com.browserstack.demo.web.BaseTest;
import com.browserstack.demo.web.Config;

/** The scan is enabled by `accessibility: true` in config/accessibility.yml. */
public class AccessibilityTest extends BaseTest {
    private static final String URL =
            Config.env("ACCESSIBILITY_URL", Config.pageUrl("accessibility.html"));

    @Test(description = "loads the accessibility sample page with all sections")
    public void loadsAllSections() {
        driver.get(URL);
        visible(By.id("images-section"), 10);

        List<String> sectionIds = List.of(
                "images-section", "forms-section", "buttons-section", "text-section",
                "links-section", "headings-section", "table-section", "controls-section",
                "media-section", "widgets-section", "language-section");
        for (String id : sectionIds) {
            assertTrue(driver.findElement(By.id(id)).isDisplayed(), id + " should be displayed");
        }
        assertEquals(driver.findElement(By.cssSelector("h1")).getText(), "Accessibility");
    }

    @Test(description = "modal dialog opens and closes")
    public void modalOpensAndCloses() {
        driver.get(URL);
        WebElement openBtn = visible(By.id("modal-open"), 10);
        scrollIntoView(openBtn);
        openBtn.click();

        visible(By.id("modal-close"), 5).click();

        Boolean open = (Boolean) ((JavascriptExecutor) driver)
                .executeScript("return document.getElementById('dialog-one').open");
        assertFalse(open, "dialog should be closed");
    }
}
