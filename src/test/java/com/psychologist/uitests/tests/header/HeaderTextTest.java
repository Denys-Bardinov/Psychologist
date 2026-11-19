package com.psychologist.uitests.tests.header;

import com.psychologist.uitests.BaseTest;
import com.psychologist.uitests.pages.Language;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * KAN-10, header texts. Manual case TC-12 (docs/test-cases/KAN-10-header-manual-test-cases.md).
 * The Russian test follows the owner's decision "Екатерина"; it fails until messages_ru.properties is changed.
 */
@Tag("ui")
@Tag("header")
class HeaderTextTest extends BaseTest {

    @Test
    @DisplayName("TC-12: Ukrainian header and tab title texts")
    void ukrainianTexts() {
        homePage().open(Language.UK)
                .verifyTabTitle("Катерина Сухорутченко — психолог")
                .header()
                .verifyLogoText("Катерина Сухорутченко")
                .verifyNavLabels("Про мене", "Послуги", "Портфоліо", "Відгуки", "Питання", "Контакти")
                .verifyBookButtonText("Записатися")
                .verifyNoPlaceholders();
    }

    @Test
    @DisplayName("TC-12: Russian header and tab title texts")
    void russianTexts() {
        homePage().open(Language.RU)
                .verifyTabTitle("Екатерина Сухорутченко — психолог")
                .header()
                .verifyLogoText("Екатерина Сухорутченко")
                .verifyNavLabels("Обо мне", "Услуги", "Портфолио", "Отзывы", "Вопросы", "Контакты")
                .verifyBookButtonText("Записаться")
                .verifyNoPlaceholders();
    }
}
