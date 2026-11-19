package com.psychologist.uitests.components;

import static com.psychologist.uitests.locators.SiteHeaderLocators.BOOK_BUTTON;
import static com.psychologist.uitests.locators.SiteHeaderLocators.BURGER;
import static com.psychologist.uitests.locators.SiteHeaderLocators.HEADER;
import static com.psychologist.uitests.locators.SiteHeaderLocators.LANGUAGE_BUTTON;
import static com.psychologist.uitests.locators.SiteHeaderLocators.LANGUAGE_LIST;
import static com.psychologist.uitests.locators.SiteHeaderLocators.LOGO;
import static com.psychologist.uitests.locators.SiteHeaderLocators.NAV_LINKS;
import static com.psychologist.uitests.locators.SiteHeaderLocators.languageOption;
import static com.psychologist.uitests.locators.SiteHeaderLocators.navLinkTo;
import static com.psychologist.uitests.locators.SitePageLocators.sectionHeading;
import static org.assertj.core.api.Assertions.assertThat;

import com.psychologist.uitests.locators.SiteHeaderLocators;
import com.psychologist.uitests.pages.BasePage;
import com.psychologist.uitests.pages.Language;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/** The header at the top of every page: logo, navigation, language switcher, booking button. Locators are in {@link SiteHeaderLocators}. */
public class SiteHeader extends BasePage {

    /**
     * Finds problems with the header row. Arguments: the header, then the items left to right.
     * An item must lie inside the header, must not wrap to a second line, and must not overlap the item before it.
     */
    private static final String ROW_PROBLEMS_SCRIPT = """
            var header = arguments[0].getBoundingClientRect();
            var problems = [];
            var previousRight = -Infinity;
            arguments[1].forEach(function (item) {
              var box = item.getBoundingClientRect();
              var name = (item.textContent || '').trim().replace(/\\s+/g, ' ') || item.className;
              if (box.top < header.top - 1 || box.bottom > header.bottom + 1) {
                problems.push('"' + name + '" is outside the header row');
              }
              var range = document.createRange();
              range.selectNodeContents(item);
              var tops = Array.prototype.map.call(range.getClientRects(), function (r) { return r.top; }).sort(function (a, b) { return a - b; });
              var lines = 0;
              tops.forEach(function (top, i) { if (i === 0 || top - tops[i - 1] > 4) { lines++; } });
              if (lines > 1) { problems.push('"' + name + '" wraps to ' + lines + ' lines'); }
              if (box.left < previousRight - 0.5) { problems.push('"' + name + '" overlaps the item before it'); }
              previousRight = Math.max(previousRight, box.right);
            });
            return problems;
            """;

    public SiteHeader(WebDriver driver) {
        super(driver);
    }

    // ---------- actions ----------

    /** Opens the language list, picks the language and waits until the new page is open. */
    public SiteHeader chooseLanguage(Language language) {
        click(LANGUAGE_BUTTON);
        click(languageOption(language.path()));
        waitUrlContains("/" + language.path() + "/");
        return this;
    }

    public SiteHeader openLanguageList() {
        click(LANGUAGE_BUTTON);
        return this;
    }

    /** Closes the language list with the same button that opened it. */
    public SiteHeader closeLanguageList() {
        click(LANGUAGE_BUTTON);
        return this;
    }

    /** Focuses the language button and presses Enter, as a keyboard user does. */
    public SiteHeader openLanguageListWithKeyboard() {
        press(LANGUAGE_BUTTON, Keys.ENTER);
        return this;
    }

    public SiteHeader pressEscape() {
        press(LANGUAGE_BUTTON, Keys.ESCAPE);
        return this;
    }

    /** Clicks the nav link to a section ("contacts") and waits until the page stops scrolling. */
    public SiteHeader goToSection(String sectionId) {
        click(navLinkTo(sectionId));
        waitUntilScrolledAndSettled();
        return this;
    }

    // ---------- checks: layout ----------

    /** Desktop header: the nav links are shown and the burger button is not. */
    public SiteHeader verifyDesktopLayout() {
        waitAllVisible(NAV_LINKS);
        waitInvisible(BURGER);
        return this;
    }

    /** Header below 1100 px: the burger button is shown and the nav links are not. */
    public SiteHeader verifyMobileLayout() {
        waitVisible(BURGER);
        waitInvisible(NAV_LINKS);
        return this;
    }

    /** Checks the computed font family of the logo, for example "Cormorant Garamond" or "Lora". */
    public SiteHeader verifyLogoFont(String fontFamily) {
        assertThat(cssValueOf(LOGO, "font-family")).as("logo font family").contains(fontFamily);
        return this;
    }

    public SiteHeader verifyLogoFontSize(int pixels) {
        assertThat(cssValueOf(LOGO, "font-size")).as("logo font size").isEqualTo(pixels + "px");
        return this;
    }

    /** Distance from the right edge of the booking button to the right edge of the page area. */
    public SiteHeader verifyRightGapAtLeast(int pixels) {
        double gap = ((Number) js(
                "return document.documentElement.clientWidth - arguments[0].getBoundingClientRect().right;",
                waitVisible(BOOK_BUTTON))).doubleValue();
        assertThat(gap).as("gap between the booking button and the right edge").isGreaterThanOrEqualTo(pixels);
        return this;
    }

    /** Logo, six nav links, language button and booking button: one row, no wrapping, no overlapping. */
    public SiteHeader verifyFitsInOneRow() {
        List<WebElement> items = Stream.of(
                        List.of(waitVisible(LOGO)),
                        waitAllVisible(NAV_LINKS),
                        List.of(waitVisible(LANGUAGE_BUTTON)),
                        List.of(waitVisible(BOOK_BUTTON)))
                .flatMap(List::stream)
                .toList();
        @SuppressWarnings("unchecked")
        List<String> problems = (List<String>) js(ROW_PROBLEMS_SCRIPT, waitVisible(HEADER), items);
        assertThat(problems).as("problems with the header row").isEmpty();
        return this;
    }

    /** Every nav link, the language button and the booking button are at least this tall. */
    public SiteHeader verifyTouchTargetsAtLeast(int pixels) {
        List<WebElement> targets = new ArrayList<>(waitAllVisible(NAV_LINKS));
        targets.add(waitVisible(LANGUAGE_BUTTON));
        targets.add(waitVisible(BOOK_BUTTON));
        List<String> tooSmall = targets.stream()
                .filter(target -> target.getSize().getHeight() < pixels)
                .map(target -> "\"" + target.getText().trim() + "\" is " + target.getSize().getHeight() + " px tall")
                .toList();
        assertThat(tooSmall).as("clickable items smaller than " + pixels + " px").isEmpty();
        return this;
    }

    /** The header is at the very top of the window and has this height, wherever the page is scrolled. */
    public SiteHeader verifyStuckToTop(int heightPixels) {
        @SuppressWarnings("unchecked")
        List<Number> box = (List<Number>) js(
                "var r = arguments[0].getBoundingClientRect(); return [r.top, r.height];", waitVisible(HEADER));
        assertThat(box.get(0).doubleValue()).as("header top").isBetween(-1.0, 1.0);
        assertThat(box.get(1).doubleValue()).as("header height").isBetween(heightPixels - 1.0, heightPixels + 1.0);
        return this;
    }

    /** The title of the section is not hidden under the header. */
    public SiteHeader verifySectionHeadingBelowHeader(String sectionId) {
        double headerBottom = ((Number) js("return arguments[0].getBoundingClientRect().bottom;", waitVisible(HEADER)))
                .doubleValue();
        double headingTop = ((Number) js("return arguments[0].getBoundingClientRect().top;",
                waitVisible(sectionHeading(sectionId)))).doubleValue();
        assertThat(headingTop).as("top of the \"" + sectionId + "\" title").isGreaterThanOrEqualTo(headerBottom);
        return this;
    }

    // ---------- checks: language list ----------

    public SiteHeader verifyLanguageListOpen() {
        waitVisible(LANGUAGE_LIST);
        assertThat(attributeOf(LANGUAGE_BUTTON, "aria-expanded")).as("aria-expanded").isEqualTo("true");
        return this;
    }

    public SiteHeader verifyLanguageListClosed() {
        waitInvisible(LANGUAGE_LIST);
        assertThat(attributeOf(LANGUAGE_BUTTON, "aria-expanded")).as("aria-expanded").isEqualTo("false");
        return this;
    }

    public SiteHeader verifyLanguageButtonFocused() {
        boolean focused = (Boolean) js("return document.activeElement === arguments[0];", waitVisible(LANGUAGE_BUTTON));
        assertThat(focused).as("language button has the focus").isTrue();
        return this;
    }

    // ---------- checks: texts ----------

    public SiteHeader verifyLogoDisplayed() {
        assertThat(isDisplayed(LOGO)).as("logo is displayed").isTrue();
        return this;
    }

    public SiteHeader verifyLogoLinksTo(Language language) {
        assertThat(attributeOf(LOGO, "href")).as("logo link").endsWith("/" + language.path() + "/");
        return this;
    }

    public SiteHeader verifyLogoText(String expected) {
        assertThat(textOf(LOGO)).as("logo text").isEqualTo(expected);
        return this;
    }

    /** The six nav labels, left to right. */
    public SiteHeader verifyNavLabels(String... expected) {
        List<String> labels = waitAllVisible(NAV_LINKS).stream().map(link -> link.getText().trim()).toList();
        assertThat(labels).as("nav labels").containsExactly(expected);
        return this;
    }

    public SiteHeader verifyBookButtonText(String expected) {
        assertThat(textOf(BOOK_BUTTON).trim()).as("booking button text").isEqualTo(expected);
        return this;
    }

    /** No [placeholder] in square brackets and no ??missing.key?? mark anywhere in the header. */
    public SiteHeader verifyNoPlaceholders() {
        String text = textOf(HEADER);
        assertThat(text).as("header text").doesNotContain("[", "]", "??");
        return this;
    }
}
