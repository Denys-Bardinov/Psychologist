package com.psychologist.uitests.driver;

import com.psychologist.uitests.config.UiConfig;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

/**
 * Starts a new browser for one test. It keeps no state: every call returns a separate session,
 * and the caller (BrowserExtension) closes it. The driver binary is found by Selenium Manager.
 */
public final class WebDriverFactory {

    private WebDriverFactory() {
    }

    public static WebDriver create(UiConfig config) {
        WebDriver driver = switch (config.browser()) {
            case CHROME -> new ChromeDriver(chromeOptions(config));
            case FIREFOX -> new FirefoxDriver(firefoxOptions(config));
            case EDGE -> new EdgeDriver(edgeOptions(config));
        };
        driver.manage().window().setSize(new Dimension(config.windowWidth(), config.windowHeight()));
        return driver;
    }

    private static ChromeOptions chromeOptions(UiConfig config) {
        ChromeOptions options = new ChromeOptions();
        if (config.headless()) {
            options.addArguments("--headless=new");
        }
        return options;
    }

    private static FirefoxOptions firefoxOptions(UiConfig config) {
        FirefoxOptions options = new FirefoxOptions();
        if (config.headless()) {
            options.addArguments("-headless");
        }
        return options;
    }

    private static EdgeOptions edgeOptions(UiConfig config) {
        EdgeOptions options = new EdgeOptions();
        if (config.headless()) {
            options.addArguments("--headless=new");
        }
        return options;
    }
}
