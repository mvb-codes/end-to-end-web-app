package com.browserstack.demo.web.tests;

import static org.testng.Assert.assertEquals;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.annotations.Test;

import com.browserstack.demo.web.BaseTest;
import com.browserstack.demo.web.Config;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import io.percy.selenium.Percy;

/** VISUAL_DIFF=0 (default) is the baseline run; VISUAL_DIFF=1 renders the intentional UI diffs. */
public class VisualRegressionTest extends BaseTest {
    private static final Path BUILD_ID_FILE = Paths.get(".percy-baseline-build-id");
    private static final boolean DIFF_ON =
            "1".equals(System.getenv("VISUAL_DIFF")) || "on".equals(System.getenv("VISUAL_DIFF"));
    private static final String PAGE_URL =
            Config.pageUrl("visual-regression.html") + "?diff=" + (DIFF_ON ? "on" : "off");

    /** Persist build.id from the local Percy CLI healthcheck for the CI approve step (baseline run only). */
    private void saveBaselineBuildId() throws Exception {
        if (DIFF_ON) return;
        HttpResponse<String> res = HttpClient.newHttpClient().send(
                HttpRequest.newBuilder(URI.create("http://127.0.0.1:5338/percy/healthcheck"))
                        .timeout(Duration.ofSeconds(5)).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        JsonNode build = new ObjectMapper().readTree(res.body()).path("build");
        String id = build.path("id").asText("");
        if (res.statusCode() != 200 || id.isEmpty()) {
            throw new IllegalStateException("Percy healthcheck did not return build.id (status="
                    + res.statusCode() + ", build=" + build + ")");
        }
        Files.writeString(BUILD_ID_FILE, id);
        System.out.println("[percy] baseline build id=" + id + " url=" + build.path("url").asText("n/a"));
    }

    private static Map<String, Object> opts(Map<String, ?> m) {
        return new java.util.HashMap<>(m);
    }

    private void center(String id) {
        WebElement el = driver.findElement(By.id(id));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'})", el);
    }

    @Test(description = "Percy feature showcase: full page, scope, ignore, regions, JS/percyCSS")
    public void percyFeatureShowcase() throws Exception {
        Percy percy = new Percy(driver);
        driver.get(PAGE_URL);
        waitFor(15).until(ExpectedConditions.presenceOfElementLocated(By.id("hero-panel")));

        // Confirm the toggle state matches the env (URL-driven; no click needed).
        Object diffState = ((JavascriptExecutor) driver).executeScript("return document.body.dataset.diff");
        assertEquals(diffState, DIFF_ON ? "on" : "off");

        // 1) Full-page capture.
        percy.screenshot("VR - Full page", Map.of(
                "fullPage", true,
                "freezeAnimatedImage", true,
                "percyCSS", ".hide-in-percy { visibility: hidden !important; }",
                "widths", List.of(375, 768, 1280),
                "minHeight", 1024,
                "responsiveSnapshotCapture", true,
                "labels", "visual-regression,full-page",
                "testCase", "percy-feature-showcase"));

        // Capture build.id while the Percy CLI is still running (needed for the CI approve step).
        saveBaselineBuildId();

        // 2) Scoped element: product card only.
        center("scoped-card");
        percy.screenshot("VR - Scoped card", Map.of(
                "scope", "#scoped-card",
                "fullPage", false,
                "labels", "visual-regression,scope"));

        // 3) Ignore the dynamic clock + ad banner; hide noise with percyCSS.
        percy.screenshot("VR - Ignore dynamic", Map.of(
                "fullPage", true,
                "ignoreRegionSelectors", List.of("#dynamic-clock", "#ad-banner"),
                "percyCSS", "#dynamic-clock { visibility: hidden !important; }"
                        + " .hide-in-percy { visibility: hidden !important; }",
                "labels", "visual-regression,ignore-regions"));

        // 4) Region algorithms: layout on the grid, ignore on the ad, intelliignore on the clock.
        percy.screenshot("VR - Layout region", Map.of(
                "fullPage", true,
                "regions", List.of(
                        percy.createRegion(opts(Map.of("elementCSS", "#layout-grid", "algorithm", "layout"))),
                        percy.createRegion(opts(Map.of("elementCSS", "#ad-banner", "algorithm", "ignore"))),
                        percy.createRegion(opts(Map.of(
                                "elementCSS", "#dynamic-clock",
                                "algorithm", "intelliignore",
                                "diffSensitivity", 2,
                                "imageIgnoreThreshold", 0.2,
                                "adsEnabled", true,
                                "bannersEnabled", true,
                                "diffIgnoreThreshold", 0.4)))),
                "labels", "visual-regression,regions"));

        // 5) Animated banner: enable JS in the Percy renderer and settle with percyCSS.
        center("animated-banner");
        percy.screenshot("VR - JS animation", Map.of(
                "scope", "#animated-banner",
                "enableJavaScript", true,
                "freezeAnimatedImage", true,
                "percyCSS", "#animated-banner .pulse-bar { animation: none !important;"
                        + " transform: none !important; opacity: 1 !important; }",
                "labels", "visual-regression,enable-javascript"));
    }
}
