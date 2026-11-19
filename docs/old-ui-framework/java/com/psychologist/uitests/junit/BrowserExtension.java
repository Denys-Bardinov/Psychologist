package com.psychologist.uitests.junit;

import com.psychologist.uitests.config.UiConfig;
import com.psychologist.uitests.driver.WebDriverFactory;
import com.psychologist.uitests.pages.Site;
import io.qameta.allure.Allure;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolver;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

/**
 * Owns the browser of one test: starts it before the test, hands a {@link Site} to the test method,
 * attaches a screenshot, page source and URL to the Allure report when the test fails, then closes the browser.
 * One test = one browser, nothing shared, so tests can run in parallel.
 *
 * Use: @ExtendWith(BrowserExtension.class) on the test class, and a "Site site" parameter on the test method.
 */
public final class BrowserExtension implements BeforeEachCallback, AfterTestExecutionCallback, ParameterResolver {

    private static final ExtensionContext.Namespace NAMESPACE = ExtensionContext.Namespace.create(BrowserExtension.class);

    /** Immutable settings, read once. The only application-wide value in the framework. */
    private static final UiConfig CONFIG = UiConfig.load();

    @Override
    public void beforeEach(ExtensionContext context) {
        WebDriver driver = WebDriverFactory.create(CONFIG);
        // The store closes the session when the test is over, also when the test or its setup failed.
        context.getStore(NAMESPACE).put(Session.class, new Session(driver));
    }

    @Override
    public void afterTestExecution(ExtensionContext context) {
        if (context.getExecutionException().isPresent()) {
            attachFailureArtifacts(session(context).driver());
        }
    }

    @Override
    public boolean supportsParameter(ParameterContext parameter, ExtensionContext context) {
        return parameter.getParameter().getType() == Site.class;
    }

    @Override
    public Object resolveParameter(ParameterContext parameter, ExtensionContext context) {
        return new Site(session(context).driver(), CONFIG);
    }

    private static Session session(ExtensionContext context) {
        return context.getStore(NAMESPACE).get(Session.class, Session.class);
    }

    private static void attachFailureArtifacts(WebDriver driver) {
        // Each capture is separate: a failure while capturing must not hide the original test failure.
        try {
            byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Allure.addAttachment("Screenshot on failure", "image/png", new ByteArrayInputStream(png), "png");
        } catch (RuntimeException ignored) {
            // browser already gone
        }
        try {
            Allure.addAttachment("Page source", "text/html",
                    new ByteArrayInputStream(driver.getPageSource().getBytes(StandardCharsets.UTF_8)), "html");
            Allure.addAttachment("Page URL", "text/plain", driver.getCurrentUrl());
        } catch (RuntimeException ignored) {
            // browser already gone
        }
    }

    /** Holds the driver in the JUnit store and quits it when the test's context is closed. */
    private record Session(WebDriver driver) implements ExtensionContext.Store.CloseableResource {
        @Override
        public void close() {
            driver.quit();
        }
    }
}
