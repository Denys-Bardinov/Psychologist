package com.psychologist.uitests.driver;

import org.openqa.selenium.WebDriver;

/**
 * What a WebDriver manager must offer to the tests. Tests and BaseTest depend on this class only,
 * so the way the browser is started (local, Selenium Grid, cloud) can change without touching them.
 */
public abstract class WebDriverManagerAbstract {

    /** Starts a new browser. {@code browser} is "chrome", "firefox" or "edge". */
    public abstract void startWebDriver(String browser);

    /** The browser started by {@link #startWebDriver(String)}. */
    public abstract WebDriver getWebDriver();

    /** Address of the site under test, for example http://localhost:8080. */
    public abstract String getBaseUrl();

    /** Closes the browser. Safe to call when no browser was started. */
    public abstract void quitWebDriver();
}
