package com.psychologist.uitests.driver;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

/**
 * Starts a browser on this computer. Selenium Manager downloads the matching driver by itself.
 *
 * Settings (all optional), pass them as -D options to Maven:
 *   -Dui.baseUrl=http://localhost:8080   address of the site (the site must already be running)
 *   -Dui.headless=false                  show the browser window (default here: window shown)
 */
public class LocalWebDriverManager extends WebDriverManagerAbstract {

    private static final String BASE_URL = System.getProperty("ui.baseUrl", "http://localhost:8080");
    private static final boolean HEADLESS = Boolean.parseBoolean(System.getProperty("ui.headless", "false"));
    private static final int WINDOW_WIDTH = 1440;
    private static final int WINDOW_HEIGHT = 900;

    private WebDriver driver;

    @Override
    public void startWebDriver(String browser) {
        driver = switch (browser.toLowerCase()) {
            case "chrome" -> chrome();
            case "firefox" -> firefox();
            case "edge" -> edge();
            default -> throw new IllegalArgumentException("Unknown browser: " + browser + " (use chrome, firefox or edge)");
        };
    }

    @Override
    public WebDriver getWebDriver() {
        if (driver == null) {
            throw new IllegalStateException("Browser is not started: call startWebDriver first");
        }
        return driver;
    }

    @Override
    public String getBaseUrl() {
        return BASE_URL;
    }

    @Override
    public void quitWebDriver() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    private static WebDriver chrome() {
        ChromeOptions options = new ChromeOptions();
        if (HEADLESS) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=" + WINDOW_WIDTH + "," + WINDOW_HEIGHT);
        return new ChromeDriver(options);
    }

    private static WebDriver firefox() {
        FirefoxOptions options = new FirefoxOptions();
        if (HEADLESS) {
            options.addArguments("-headless");
        }
        options.addArguments("--width=" + WINDOW_WIDTH, "--height=" + WINDOW_HEIGHT);
        return new FirefoxDriver(options);
    }

    private static WebDriver edge() {
        EdgeOptions options = new EdgeOptions();
        if (HEADLESS) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=" + WINDOW_WIDTH + "," + WINDOW_HEIGHT);
        return new EdgeDriver(options);
    }
}
