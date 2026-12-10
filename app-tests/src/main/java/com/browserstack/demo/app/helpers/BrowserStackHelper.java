package com.browserstack.demo.app.helpers;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.remote.RemoteWebDriver;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import io.appium.java_client.android.AndroidDriver;

/** BrowserStack App Automate helpers: media upload, executor commands, network profile, file push. */
public final class BrowserStackHelper {
    private BrowserStackHelper() {}

    private static final ObjectMapper JSON = new ObjectMapper();
    private static final HttpClient HTTP = HttpClient.newHttpClient();
    private static final String API = "https://api-cloud.browserstack.com";

    /** docs/assets and web-tests/fixtures hold the shared sample files. */
    private static final List<Path> ASSET_DIRS = List.of(
            Paths.get("..", "docs", "assets"),
            Paths.get("..", "web-tests", "fixtures"));

    private static String authHeader() {
        String user = System.getenv("BROWSERSTACK_USERNAME");
        String key = System.getenv("BROWSERSTACK_ACCESS_KEY");
        if (user == null || user.isEmpty()) throw new IllegalStateException("BROWSERSTACK_USERNAME is not available.");
        if (key == null || key.isEmpty()) throw new IllegalStateException("BROWSERSTACK_ACCESS_KEY is not available.");
        return "Basic " + Base64.getEncoder().encodeToString((user + ":" + key).getBytes(StandardCharsets.UTF_8));
    }

    public static Path assetPath(String name) {
        for (Path dir : ASSET_DIRS) {
            Path p = dir.resolve(name).toAbsolutePath().normalize();
            if (Files.exists(p)) return p;
        }
        throw new IllegalStateException("Asset not found in: " + ASSET_DIRS + " (" + name + ")");
    }

    /** Uploads a media file (image/video/audio) and returns its media_url (media://...). */
    public static String uploadMedia(String fileName, String customId) {
        try {
            Path file = assetPath(fileName);
            String boundary = "----bs" + UUID.randomUUID();
            ByteArrayOutputStream body = new ByteArrayOutputStream();
            String head = "--" + boundary + "\r\nContent-Disposition: form-data; name=\"file\"; filename=\""
                    + file.getFileName() + "\"\r\nContent-Type: application/octet-stream\r\n\r\n";
            body.write(head.getBytes(StandardCharsets.UTF_8));
            body.write(Files.readAllBytes(file));
            String tail = "\r\n--" + boundary + "\r\nContent-Disposition: form-data; name=\"custom_id\"\r\n\r\n"
                    + customId + "\r\n--" + boundary + "--\r\n";
            body.write(tail.getBytes(StandardCharsets.UTF_8));

            HttpRequest req = HttpRequest.newBuilder(URI.create(API + "/app-automate/upload-media"))
                    .header("Authorization", authHeader())
                    .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                    .POST(HttpRequest.BodyPublishers.ofByteArray(body.toByteArray()))
                    .build();
            HttpResponse<String> res = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() / 100 != 2) {
                // Never print request config/auth: report only the status.
                throw new IllegalStateException("Media upload failed: HTTP " + res.statusCode());
            }
            JsonNode url = JSON.readTree(res.body()).path("media_url");
            if (url.isMissingNode() || url.asText().isEmpty()) {
                throw new IllegalStateException("BrowserStack media upload did not return media_url.");
            }
            return url.asText();
        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) Thread.currentThread().interrupt();
            throw new IllegalStateException("Media upload failed: " + e.getMessage(), e);
        }
    }

    public static Object executor(RemoteWebDriver driver, String action, Map<String, Object> args) {
        try {
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("action", action);
            payload.put("arguments", args);
            return ((JavascriptExecutor) driver)
                    .executeScript("browserstack_executor: " + JSON.writeValueAsString(payload));
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    public static void injectCameraImage(RemoteWebDriver driver, String fileName, String customId) {
        executor(driver, "cameraImageInjection", Map.of("imageUrl", uploadMedia(fileName, customId)));
    }

    public static void injectCameraVideo(RemoteWebDriver driver, String fileName, String customId) {
        executor(driver, "cameraVideoInjection", Map.of("videoUrl", uploadMedia(fileName, customId)));
    }

    public static void injectAudio(RemoteWebDriver driver, String fileName, String customId) {
        // "injectAudio" is the action BrowserStack accepts; "audioInjection" is rejected.
        executor(driver, "injectAudio", Map.of("audioUrl", uploadMedia(fileName, customId)));
    }

    /** Android: pushes a local asset to the device (e.g. /sdcard/Download/sample.pdf). */
    public static void pushFileToDevice(AndroidDriver driver, String fileName, String devicePath) {
        try {
            driver.pushFile(devicePath, assetPath(fileName).toFile());
        } catch (IOException e) {
            throw new IllegalStateException("Could not push " + fileName + " to " + devicePath, e);
        }
    }

    /** Switches the session's network profile (e.g. "no-network", "reset") through the REST API. */
    public static void setNetworkProfile(RemoteWebDriver driver, String profile) {
        String sessionId = driver.getSessionId() == null ? null : driver.getSessionId().toString();
        if (sessionId == null) throw new IllegalStateException("BrowserStack session ID is not available.");
        try {
            HttpRequest req = HttpRequest.newBuilder(
                            URI.create(API + "/app-automate/sessions/" + sessionId + "/update_network.json"))
                    .header("Authorization", authHeader())
                    .header("Content-Type", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(
                            JSON.writeValueAsString(Map.of("networkProfile", profile))))
                    .build();
            HttpResponse<String> res = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() / 100 != 2) {
                throw new IllegalStateException("Network update failed: HTTP " + res.statusCode());
            }
        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) Thread.currentThread().interrupt();
            throw new IllegalStateException("Network update failed: " + e.getMessage(), e);
        }
    }
}
