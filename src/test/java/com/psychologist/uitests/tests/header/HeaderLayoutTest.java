package com.psychologist.uitests.tests.header;

import com.psychologist.uitests.BaseTest;
import com.psychologist.uitests.pages.Language;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

/** KAN-10, header layout from 1100 px. Manual cases: docs/test-cases/KAN-10-header-manual-test-cases.md */
@Tag("ui")
@Tag("header")
class HeaderLayoutTest extends BaseTest {

    @Test
    @DisplayName("TC-05: at 1099 px the old header with the burger button and the Lora logo is shown")
    void belowBreakpointShowsOldHeader() {
        homePage().open(Language.UK)
                .setViewportWidth(1099)
                .header()
                .verifyMobileLayout()
                .verifyLogoFont("Lora");
    }

    @ParameterizedTest(name = "TC-05: at {0} px the desktop header with the Cormorant Garamond logo is shown")
    @ValueSource(ints = {1100, 1101})
    void fromBreakpointShowsDesktopHeader(int width) {
        homePage().open(Language.UK)
                .setViewportWidth(width)
                .header()
                .verifyDesktopLayout()
                .verifyLogoFont("Cormorant Garamond");
    }

    @ParameterizedTest(name = "TC-06: at {0} px the logo is {1} px")
    @CsvSource({"1279,24", "1280,28", "1281,28"})
    void logoSizeChangesAt1280(int width, int expectedFontSize) {
        homePage().open(Language.UK)
                .setViewportWidth(width)
                .header()
                .verifyLogoFontSize(expectedFontSize);
    }

    @ParameterizedTest(name = "TC-07: {0} at {1} px, the button is at least 40 px from the right edge")
    @CsvSource({"UK,1100", "UK,1279", "RU,1100", "RU,1279"})
    void rightGapIs40pxBelow1280(Language language, int width) {
        homePage().open(language)
                .setViewportWidth(width)
                .header()
                .verifyRightGapAtLeast(40);
    }

    @ParameterizedTest(name = "TC-08: {0} at {1} px, the button is at least 120 px from the right edge")
    @CsvSource({"UK,1280", "UK,1536", "RU,1280", "RU,1536"})
    void rightGapIs120pxFrom1280(Language language, int width) {
        homePage().open(language)
                .setViewportWidth(width)
                .header()
                .verifyRightGapAtLeast(120);
    }

    @ParameterizedTest(name = "TC-09: {0} at 1100 px, everything fits in one row and the page does not scroll sideways")
    @EnumSource(Language.class)
    void headerFitsOnTheTightestDesktopWidth(Language language) {
        homePage().open(language)
                .setViewportWidth(1100)
                .verifyNoHorizontalScroll()
                .header()
                .verifyDesktopLayout()
                .verifyFitsInOneRow();
    }

    @ParameterizedTest(name = "TC-31: {0} at {1} px, every clickable header item is at least 48 px tall")
    @CsvSource({"UK,1100", "UK,1280", "UK,1536", "RU,1100", "RU,1280", "RU,1536"})
    void touchTargetsAre48px(Language language, int width) {
        homePage().open(language)
                .setViewportWidth(width)
                .header()
                .verifyTouchTargetsAtLeast(48);
    }
}
