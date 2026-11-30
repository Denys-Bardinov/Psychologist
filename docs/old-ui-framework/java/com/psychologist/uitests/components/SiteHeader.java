package com.psychologist.uitests.components;

import io.qameta.allure.Allure;
import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** The sticky header: logo, navigation, language switcher, booking button. */
public final class SiteHeader {

    private static final By HEADER = By.cssSelector("header.hdr");
    private static final By LOGO = By.cssSelector("header.hdr a.logo");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public SiteHeader(WebDriver driver, Duration timeout) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, timeout);
        wait.until(ExpectedConditions.visibilityOfElementLocated(HEADER));
    }

    public boolean isDisplayed() {
        return driver.findElement(HEADER).isDisplayed();
    }

    public String logoText() {
        return Allure.step("Read the logo text", () -> logo().getText());
    }

    public String logoHref() {
        return Allure.step("Read the logo link", () -> logo().getAttribute("href"));
    }

    private WebElement logo() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(LOGO));
    }
}
