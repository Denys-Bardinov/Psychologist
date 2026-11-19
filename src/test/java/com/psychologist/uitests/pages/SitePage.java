package com.psychologist.uitests.pages;

import static com.psychologist.uitests.locators.BaseLocators.HTML;
import static org.assertj.core.api.Assertions.assertThat;

import com.psychologist.uitests.components.SiteHeader;
import java.net.URI;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriver.Window;

/** What every page of the site has in common: the header, the language, scrolling and the window size. */
public abstract class SitePage extends BasePage {

    private final String baseUrl;

    protected SitePage(WebDriver driver, String baseUrl) {
        super(driver);
        this.baseUrl = baseUrl;
    }

    /** Opens a path of the site, for example "/uk/privacy/". */
    protected void openPath(String path) {
        open(baseUrl + path);
    }

    public SiteHeader header() {
        return new SiteHeader(driver);
    }

    /** Switches the language with the header switcher and waits for the new page. */
    public SitePage chooseLanguage(Language language) {
        header().chooseLanguage(language);
        return this;
    }

    /**
     * Sets the width of the page area (the number the CSS breakpoints use, scrollbar included), not the width of
     * the browser window with its frame: the window is resized, measured and corrected.
     */
    public SitePage setViewportWidth(int width) {
        Window window = driver.manage().window();
        int height = window.getSize().getHeight();
        window.setSize(new Dimension(width, height));
        int missing = width - viewportWidth();
        if (missing != 0) {
            window.setSize(new Dimension(width + missing, height));
        }
        waitUntil(d -> viewportWidth() == width);
        return this;
    }

    /** Clicks the header link to a section ("contacts") and waits until the page stops scrolling. */
    public SitePage goToSection(String sectionId) {
        header().goToSection(sectionId);
        return this;
    }

    /** The header is at the top of the window and has this height, wherever the page is scrolled. */
    public SitePage verifyHeaderStuckToTop(int heightPixels) {
        header().verifyStuckToTop(heightPixels);
        return this;
    }

    /** The title of the section is not hidden under the header. */
    public SitePage verifySectionHeadingBelowHeader(String sectionId) {
        header().verifySectionHeadingBelowHeader(sectionId);
        return this;
    }

    public SitePage scrollToBottom() {
        js("window.scrollTo({top: document.documentElement.scrollHeight, behavior: 'instant'});");
        return this;
    }

    public SitePage scrollToTop() {
        js("window.scrollTo({top: 0, behavior: 'instant'});");
        return this;
    }

    /** Checks that the html "lang" attribute of the page that is open now is this language. */
    public SitePage verifyLanguage(Language language) {
        assertThat(attributeOf(HTML, "lang")).as("html lang").isEqualTo(language.path());
        return this;
    }

    /** Checks the path of the address (without host, query and #anchor), for example "/ru/privacy/". */
    public SitePage verifyPath(String expectedPath) {
        assertThat(URI.create(driver.getCurrentUrl()).getPath()).as("address path").isEqualTo(expectedPath);
        return this;
    }

    /** Checks the "lang" cookie that the language switcher saves. */
    public SitePage verifyLanguageCookie(Language language) {
        Cookie cookie = waitUntil(d -> d.manage().getCookieNamed("lang"));
        assertThat(cookie.getValue()).as("lang cookie").isEqualTo(language.path());
        return this;
    }

    public SitePage verifyTabTitle(String expectedTitle) {
        waitUntil(d -> !d.getTitle().isEmpty());
        assertThat(driver.getTitle()).as("tab title").isEqualTo(expectedTitle);
        return this;
    }

    public SitePage verifyNoHorizontalScroll() {
        boolean noScroll = (Boolean) js("return document.documentElement.scrollWidth <= document.documentElement.clientWidth;");
        assertThat(noScroll).as("page has no horizontal scroll").isTrue();
        return this;
    }

    private int viewportWidth() {
        return ((Number) js("return window.innerWidth;")).intValue();
    }
}
