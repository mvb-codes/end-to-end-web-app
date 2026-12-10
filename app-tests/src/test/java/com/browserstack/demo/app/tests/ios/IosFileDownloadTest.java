package com.browserstack.demo.app.tests.ios;

import static org.testng.Assert.assertEquals;

import java.time.Duration;

import org.testng.annotations.Test;

import com.browserstack.demo.app.base.IosBaseTest;
import com.browserstack.demo.app.pages.IosPage;

public class IosFileDownloadTest extends IosBaseTest {

    @Test(description = "iOS File download: download the sample PDF and confirm it was downloaded")
    public void downloadSamplePdf() {
        IosPage ios = new IosPage(driver);
        ios.openFiles();

        ios.clickWhenReady(ios.byLabel("Download sample PDF"));
        ios.displayed(ios.byLabel("File Downloaded ✓"), Duration.ofSeconds(15));
        ios.clickWhenReady(ios.byLabel("Later"));

        String status = ios.displayed(ios.byLabel("Downloaded: nexus_demo_info.pdf"), Duration.ofSeconds(10)).getText();
        assertEquals(status, "Downloaded: nexus_demo_info.pdf");
    }
}
