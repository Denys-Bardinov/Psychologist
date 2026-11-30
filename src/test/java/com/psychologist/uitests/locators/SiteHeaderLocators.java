package com.psychologist.uitests.locators;

import org.openqa.selenium.By;

/** Locators of the site header (see templates/fragments/layout.html). */
public final class SiteHeaderLocators extends BaseLocators {

    public static final By HEADER = By.xpath("//header[contains(@class,'hdr')]");
    public static final By LOGO = By.xpath("//header[contains(@class,'hdr')]//a[contains(@class,'logo')]");
    /** The six navigation links of the desktop header, left to right. */
    public static final By NAV_LINKS = By.xpath("//header[contains(@class,'hdr')]//nav[contains(@class,'nav')]/a");
    public static final By LANGUAGE_BUTTON = By.xpath("//div[@data-lang-switcher]/button[contains(@class,'lang')]");
    public static final By LANGUAGE_LIST = By.xpath("//div[@data-lang-switcher]/ul");
    public static final By BOOK_BUTTON = By.xpath("//header[contains(@class,'hdr')]//a[contains(@class,'cta')]");
    /** The burger button of the mobile header; hidden from 1100 px. */
    public static final By BURGER = By.xpath("//header[contains(@class,'hdr')]//button[@data-menu-open]");

    /** A language in the open list; {@code code} is "uk" or "ru". */
    public static By languageOption(String code) {
        return By.xpath("//div[@data-lang-switcher]//a[@data-lang='" + code + "']");
    }

    /** The nav link that leads to a section, for example "contacts" (matched by the #anchor in its address). */
    public static By navLinkTo(String sectionId) {
        return By.xpath("//header[contains(@class,'hdr')]//nav[contains(@class,'nav')]/a[contains(@href,'#" + sectionId + "')]");
    }

    private SiteHeaderLocators() {
    }
}
