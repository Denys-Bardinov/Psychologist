package com.psychologist.uitests.tests.header;

import com.psychologist.uitests.BaseTest;
import com.psychologist.uitests.pages.Language;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** KAN-10, sticky header. Manual case TC-19 (docs/test-cases/KAN-10-header-manual-test-cases.md). */
@Tag("ui")
@Tag("header")
class StickyHeaderTest extends BaseTest {

    @Test
    @DisplayName("TC-19: the header stays at the top, 76 px high, at the top, at the bottom and after a jump to a section")
    void headerStaysAtTheTopWhileScrolling() {
        homePage().open(Language.UK)
                .setViewportWidth(1280)
                .verifyHeaderStuckToTop(76)
                .scrollToBottom()
                .verifyHeaderStuckToTop(76)
                .scrollToTop()
                .verifyHeaderStuckToTop(76)
                .goToSection("contacts")
                .verifyHeaderStuckToTop(76)
                .verifySectionHeadingBelowHeader("contacts");
    }
}
