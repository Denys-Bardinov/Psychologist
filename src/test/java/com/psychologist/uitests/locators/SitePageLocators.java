package com.psychologist.uitests.locators;

import org.openqa.selenium.By;

/** Locators that every page of the site has. */
public final class SitePageLocators extends BaseLocators {

    /** The title (h2) of a section of the home page, for example "contacts". */
    public static By sectionHeading(String sectionId) {
        return By.xpath("//section[@id='" + sectionId + "']//h2");
    }

    private SitePageLocators() {
    }
}
