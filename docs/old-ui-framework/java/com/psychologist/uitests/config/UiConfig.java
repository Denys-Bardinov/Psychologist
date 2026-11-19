package com.psychologist.uitests.config;

import java.net.URI;
import java.time.Duration;

/**
 * Immutable run settings. Each value is read from a system property (-Dui.baseUrl=...),
 * then from an environment variable (UI_BASE_URL), then falls back to the default.
 * No secrets belong here; the site has no logins.
 */
public record UiConfig(URI baseUrl, Browser browser, boolean headless, Duration timeout, int windowWidth, int windowHeight) {

    public static UiConfig load() {
        return new UiConfig(
                URI.create(trimTrailingSlash(setting("ui.baseUrl", "UI_BASE_URL", "http://localhost:8080"))),
                Browser.parse(setting("ui.browser", "UI_BROWSER", "chrome")),
                Boolean.parseBoolean(setting("ui.headless", "UI_HEADLESS", "true")),
                Duration.ofSeconds(Long.parseLong(setting("ui.timeoutSeconds", "UI_TIMEOUT_SECONDS", "10"))),
                Integer.parseInt(setting("ui.windowWidth", "UI_WINDOW_WIDTH", "1440")),
                Integer.parseInt(setting("ui.windowHeight", "UI_WINDOW_HEIGHT", "900")));
    }

    private static String setting(String property, String envVariable, String defaultValue) {
        String fromProperty = System.getProperty(property);
        if (fromProperty != null && !fromProperty.isBlank()) {
            return fromProperty;
        }
        String fromEnv = System.getenv(envVariable);
        if (fromEnv != null && !fromEnv.isBlank()) {
            return fromEnv;
        }
        return defaultValue;
    }

    private static String trimTrailingSlash(String url) {
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }
}
