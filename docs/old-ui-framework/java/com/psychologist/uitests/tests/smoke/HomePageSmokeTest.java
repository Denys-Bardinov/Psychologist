package com.psychologist.uitests.tests.smoke;

import static org.assertj.core.api.Assertions.assertThat;

import com.psychologist.uitests.junit.BrowserExtension;
import com.psychologist.uitests.pages.Language;
import com.psychologist.uitests.pages.Site;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** First end-to-end check: the site opens in each language and shows its header. */
@ExtendWith(BrowserExtension.class)
@Tag("ui")
@Tag("smoke")
@Feature("Home page")
class HomePageSmokeTest {

    @ParameterizedTest(name = "{0}")
    @EnumSource(Language.class)
    @DisplayName("The home page opens in the chosen language with the header visible")
    void homePageOpensInChosenLanguage(Language language, Site site) {
        var home = site.open(language);

        assertThat(home.htmlLang()).isEqualTo(language.path());
        assertThat(home.header().isDisplayed()).isTrue();
        assertThat(home.header().logoHref()).endsWith("/" + language.path() + "/");
    }
}
