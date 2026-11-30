package com.psychologist.uitests.pages;

import java.time.Duration;
import java.util.List;
import java.util.function.Function;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Parent of every page object and component. Holds the browser and the waits, so a page never
 * calls Selenium without waiting for the element first. Tests do not use this class directly.
 */
public abstract class BasePage {

    /** How long to wait for an element before the test fails. */
    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    /** For "is it there?" checks, where a missing element is a normal answer. */
    private static final Duration SHORT_TIMEOUT = Duration.ofSeconds(2);

    protected final WebDriver driver;
    private final WebDriverWait wait;
    private final WebDriverWait shortWait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, TIMEOUT);
        this.shortWait = new WebDriverWait(driver, SHORT_TIMEOUT);
    }

    /** Waits until the element is in the page and visible, then returns it. */
    protected WebElement waitVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /** Waits until at least one element is visible, then returns all elements found by the locator. */
    protected List<WebElement> waitAllVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
    }

    /** Waits until the element is visible and enabled, then returns it. */
    protected WebElement waitClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    /** Waits for the element to be clickable, then clicks it. */
    protected void click(By locator) {
        waitClickable(locator).click();
    }

    /** Waits for the element to be visible, clears it and types the text. */
    protected void type(By locator, String text) {
        WebElement field = waitVisible(locator);
        field.clear();
        field.sendKeys(text);
    }

    /** Waits for the element to be visible and returns its text. */
    protected String textOf(By locator) {
        return waitVisible(locator).getText();
    }

    /** Waits until the address of the page contains the text. */
    protected void waitUrlContains(String part) {
        wait.until(ExpectedConditions.urlContains(part));
    }

    /** Opens the full address in the browser. The browser itself waits for the page to load. */
    protected void open(String url) {
        driver.get(url);
    }

    /** True if the element becomes visible within a short time, false if not. Never throws. */
    protected boolean isDisplayed(By locator) {
        try {
            shortWait.until(ExpectedConditions.visibilityOfElementLocated(locator));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** Waits until the element is gone or hidden. */
    protected void waitInvisible(By locator) {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    /** Waits for the element to be in the page and returns the value of its attribute (null if it has none). */
    protected String attributeOf(By locator, String attribute) {
        return wait.until(ExpectedConditions.presenceOfElementLocated(locator)).getDomAttribute(attribute);
    }

    /** Waits for the element to be visible and returns the computed value of a CSS property, for example "24px". */
    protected String cssValueOf(By locator, String property) {
        return waitVisible(locator).getCssValue(property);
    }

    /** Presses a key on the element (the element is focused first). */
    protected void press(By locator, CharSequence key) {
        waitVisible(locator).sendKeys(key);
    }

    /** Scrolls the element into the middle of the screen. */
    protected void scrollTo(By locator) {
        WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
    }

    /** Runs JavaScript in the page; the script must "return" its result. */
    protected Object js(String script, Object... arguments) {
        return ((JavascriptExecutor) driver).executeScript(script, arguments);
    }

    /** Waits until the condition returns something other than null or false, then returns it. */
    protected <T> T waitUntil(Function<WebDriver, T> condition) {
        return wait.until(condition::apply);
    }

    /** Waits until the page has scrolled away from the top and then stopped moving (smooth scrolling ends). */
    protected void waitUntilScrolledAndSettled() {
        waitUntil(d -> ((Number) js("return window.pageYOffset;")).doubleValue() > 0);
        ((JavascriptExecutor) driver).executeAsyncScript(
                "var done = arguments[arguments.length - 1]; var last = -1; var same = 0;"
                        + "function tick() {"
                        + "  var y = window.pageYOffset;"
                        + "  if (y === last) { same++; } else { same = 0; last = y; }"
                        + "  if (same >= 10) { done(y); } else { requestAnimationFrame(tick); }"
                        + "}"
                        + "tick();");
    }
}
