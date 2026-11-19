package com.psychologist.uitests.tests;

import com.psychologist.uitests.BaseTest;
import com.psychologist.uitests.pages.Language;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("ui")
class HomePageTest extends BaseTest {

    @Test
    void ukrainianHomePageOpensWithHeader() {
        homePage().open(Language.UK)
                .verifyLanguage(Language.UK)
                .header()
                .verifyLogoDisplayed()
                .verifyLogoLinksTo(Language.UK);
    }

    @Test
    void languageSwitcherOpensRussianPage() {
        homePage().open(Language.UK)
                .chooseLanguage(Language.RU)
                .verifyLanguage(Language.RU)
                .header()
                .verifyLogoLinksTo(Language.RU);
    }
}
