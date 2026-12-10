package com.browserstack.demo.app.tests.android;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.time.Duration;

import org.openqa.selenium.By;
import org.testng.annotations.Test;

import com.browserstack.demo.app.base.AndroidBaseTest;
import com.browserstack.demo.app.pages.StandalonePage;

public class FileUploadDownloadTest extends AndroidBaseTest {

    @Test(description = "Files: upload the sample PDF and download the sample PDF into Downloads")
    public void uploadAndDownload() {
        StandalonePage standalone = new StandalonePage(driver);
        standalone.openFiles();

        By noFile = standalone.textView("No file selected");
        assertTrue(standalone.displayed(noFile, Duration.ofSeconds(10)).isDisplayed(),
                "Files screen should show \"No file selected\" before upload");

        standalone.uploadSamplePdf();

        standalone.displayed(standalone.byUiSelector("textStartsWith(\"Uploaded:\")"), Duration.ofSeconds(15));
        assertFalse(standalone.isDisplayedNow(noFile), "\"No file selected\" should be gone after upload");

        standalone.downloadSamplePdf();

        String saved = standalone.displayed(
                standalone.byUiSelector("textStartsWith(\"Saved to Downloads\")"), Duration.ofSeconds(15)).getText();
        assertTrue(saved.contains(".pdf"), "Download confirmation should name a .pdf file but was: " + saved);
    }
}
