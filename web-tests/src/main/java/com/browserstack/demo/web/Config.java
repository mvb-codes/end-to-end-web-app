package com.browserstack.demo.web;

/** Demo site origin for page tests. Override with BASE_URL (e.g. http://localhost:3000 with BrowserStack Local). */
public final class Config {
    private Config() {}

    public static final String BASE_URL = env("BASE_URL", "https://browserstackce.github.io/features-demo-web")
            .replaceAll("/$", "");

    public static String pageUrl(String path) {
        String normalized = path.startsWith("/") ? path : "/" + path;
        return BASE_URL + normalized;
    }

    public static String env(String name, String fallback) {
        String v = System.getenv(name);
        return (v == null || v.isEmpty()) ? fallback : v;
    }
}
