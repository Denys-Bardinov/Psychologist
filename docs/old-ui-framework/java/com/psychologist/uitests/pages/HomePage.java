package com.psychologist.uitests.pages;

import com.psychologist.uitests.components.SiteHeader;
import io.qameta.allure.Allure;
import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * The one-page site. Pages expose actions (they return the page or component you are on, or the next one)
 * and read-only questions. They never assert; the test does.
 */
public final class HomePage {

    private static final By ROOT = By.tagName("html");

    private final WebDriver driver;
    private final Duration timeout;

    HomePage(WebDriver driver, Duration timeout) {
        this.driver = driver;
        this.timeout = timeout;
        // The page is ready when the sticky header is visible.
        header();
    }

    public SiteHeader header() {
        return new SiteHeader(driver, timeout);
    }

    /** The value of the lang attribute of the page, for example "uk". */
    public String htmlLang() {
        return Allure.step("Read the page language", () -> driver.findElement(ROOT).getAttribute("lang"));
    }

    public String url() {
        return driver.getCurrentUrl();
    }

    public HomePage waitUntilUrlContains(String part) {
        new WebDriverWait(driver, timeout).until(ExpectedConditions.urlContains(part));
        return this;
    }
}
