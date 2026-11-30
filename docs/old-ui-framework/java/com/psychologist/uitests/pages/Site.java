package com.psychologist.uitests.pages;

import com.psychologist.uitests.config.UiConfig;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.WebDriver;

/**
 * Entry point of every test: opens the site in a language and returns the home page.
 * One Site belongs to one test and one browser. BrowserExtension passes it into the test method.
 */
public final class Site {

    private static final String COOKIE_CONSENT = "cookie_consent";

    private final WebDriver driver;
    private final UiConfig config;

    public Site(WebDriver driver, UiConfig config) {
        this.driver = driver;
        this.config = config;
    }

    /** Opens the home page with the cookie banner already answered, so it does not cover the page. */
    public HomePage open(Language language) {
        // A cookie can only be set for a page of the site, so load the site first.
        driver.get(config.baseUrl().toString() + "/");
        driver.manage().addCookie(new Cookie.Builder(COOKIE_CONSENT, "necessary").path("/").build());
        return openFresh(language);
    }

    /** Opens the home page as a first-time visitor (the cookie banner is shown if the cookie is absent). */
    public HomePage openFresh(Language language) {
        driver.get(config.baseUrl() + "/" + language.path() + "/");
        return new HomePage(driver, config.timeout());
    }
}
