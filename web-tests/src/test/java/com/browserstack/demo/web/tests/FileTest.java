package com.browserstack.demo.web.tests;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.annotations.Test;

import com.browserstack.demo.web.BaseTest;
import com.browserstack.demo.web.Config;

public class FileTest extends BaseTest {
    private static final String FILE_OPS_URL = Config.pageUrl("file-ops.html");
    private static final Path FIXTURE = Paths.get("fixtures", "sample.txt").toAbsolutePath();

    @Test(description = "File Upload: upload sample.txt and verify result panel")
    public void fileUpload() throws IOException {
        driver.get(FILE_OPS_URL);
        JavascriptExecutor js = (JavascriptExecutor) driver;
        // The input is hidden by design (class="hidden"): wait for it to exist, not to be visible.
        waitFor(10).until(ExpectedConditions.presenceOfElementLocated(By.id("file-upload")));

        // Highlight the upload drop zone and reveal the hidden input so it is visible in the recording.
        js.executeScript("const label = document.querySelector('label');"
                + "if (label) { label.style.border='3px solid #2563eb'; label.style.background='#dbeafe'; }");
        js.executeScript("const input = document.getElementById('file-upload');"
                + "input.style.display='block'; input.style.position='relative'; input.style.zIndex='9999';"
                + "input.style.opacity='1'; input.style.width='100%'; input.style.marginTop='8px';");

        // Inject a synthetic File via DataTransfer and dispatch the change event.
        String content = Files.readString(FIXTURE, StandardCharsets.UTF_8);
        String name = FIXTURE.getFileName().toString();
        js.executeScript("const input = document.getElementById('file-upload');"
                + "const blob = new Blob([arguments[0]], { type: 'text/plain' });"
                + "const file = new File([blob], arguments[1], { type: 'text/plain' });"
                + "const dt = new DataTransfer(); dt.items.add(file); input.files = dt.files;"
                + "input.dispatchEvent(new Event('change', { bubbles: true }));", content, name);

        waitFor(10).until(ExpectedConditions.visibilityOfElementLocated(By.id("upload-result")));
        String details = driver.findElement(By.id("upload-details")).getText();
        assertFalse(details.isEmpty(), "Upload details should be populated");
    }

    @Test(description = "PDF Download: click Generate & Download PDF and verify download link")
    public void pdfDownload() {
        driver.get(FILE_OPS_URL);
        WebElement generateBtn = visible(By.id("generate-pdf-btn"), 10);
        scrollIntoView(generateBtn);
        generateBtn.click();

        WebElement link = waitFor(10).until(ExpectedConditions.visibilityOfElementLocated(By.id("download-pdf")));
        // The app generates a client-side Blob URL (blob:https://...).
        String href = link.getAttribute("href");
        assertNotNull(href, "download link should have an href");
        assertFalse(href.isEmpty(), "download link href should be non-empty");
    }
}
