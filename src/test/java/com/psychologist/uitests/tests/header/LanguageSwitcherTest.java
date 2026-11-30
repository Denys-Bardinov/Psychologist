package com.psychologist.uitests.tests.header;

import com.psychologist.uitests.BaseTest;
import com.psychologist.uitests.pages.Language;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * KAN-10, language switcher in the header. Manual cases TC-13, TC-15, TC-17
 * (docs/test-cases/KAN-10-header-manual-test-cases.md). TC-13 rule R5 (the #anchor) is not automated: the
 * expected behaviour is not confirmed by the owner yet.
 */
@Tag("ui")
@Tag("header")
class LanguageSwitcherTest extends BaseTest {

    @ParameterizedTest(name = "TC-13: on the {0} home page choosing {1} opens {2}")
    @CsvSource({"UK,RU,/ru/", "RU,UK,/uk/", "UK,UK,/uk/"})
    void switchOnHomePage(Language from, Language chosen, String expectedPath) {
        homePage().open(from)
                .chooseLanguage(chosen)
                .verifyPath(expectedPath)
                .verifyLanguage(chosen)
                .verifyLanguageCookie(chosen);
    }

    @Test
    @DisplayName("TC-13: on the Ukrainian privacy page choosing Russian opens the Russian privacy page")
    void switchOnPrivacyPageKeepsThePage() {
        privacyPage().open(Language.UK)
                .chooseLanguage(Language.RU)
                .verifyPath("/ru/privacy/")
                .verifyLanguage(Language.RU)
                .verifyLanguageCookie(Language.RU);
    }

    @Test
    @DisplayName("TC-15: the language list opens and closes with the button")
    void languageListOpensAndClosesWithTheButton() {
        homePage().open(Language.UK)
                .header()
                .openLanguageList()
                .verifyLanguageListOpen()
                .closeLanguageList()
                .verifyLanguageListClosed();
    }

    @Test
    @DisplayName("TC-17: Escape closes the language list and the focus goes back to the button")
    void escapeClosesTheListAndReturnsFocus() {
        homePage().open(Language.UK)
                .header()
                .openLanguageListWithKeyboard()
                .verifyLanguageListOpen()
                .pressEscape()
                .verifyLanguageListClosed()
                .verifyLanguageButtonFocused();
    }
}
