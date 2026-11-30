package com.psychologist.uitests;

import com.psychologist.uitests.driver.LocalWebDriverManager;
import com.psychologist.uitests.driver.WebDriverManagerAbstract;
import com.psychologist.uitests.pages.HomePage;
import com.psychologist.uitests.pages.PrivacyPage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

/**
 * Parent of every UI test. Before each test it starts a fresh browser, after each test it closes it.
 * One test = one browser, nothing is shared between tests.
 *
 * The browser comes from a {@link WebDriverManagerAbstract}; settings are described in {@link LocalWebDriverManager}.
 * Choose the browser with -Dui.browser=chrome|firefox|edge (default: chrome).
 */
public abstract class BaseTest {

    private static final String BROWSER = System.getProperty("ui.browser", "chrome");

    protected WebDriverManagerAbstract webDriverManager;

    @BeforeEach
    void startBrowser() {
        webDriverManager = new LocalWebDriverManager();
        webDriverManager.startWebDriver(BROWSER);
    }

    @AfterEach
    void stopBrowser() {
        webDriverManager.quitWebDriver();
    }

    /** Entry point of every scenario: the home page object of the running browser. */
    protected HomePage homePage() {
        return new HomePage(webDriverManager.getWebDriver(), webDriverManager.getBaseUrl());
    }

    protected PrivacyPage privacyPage() {
        return new PrivacyPage(webDriverManager.getWebDriver(), webDriverManager.getBaseUrl());
    }
}
