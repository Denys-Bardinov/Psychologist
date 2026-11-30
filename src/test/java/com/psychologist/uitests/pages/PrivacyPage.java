package com.psychologist.uitests.pages;

import org.openqa.selenium.WebDriver;

/** The privacy page (/uk/privacy/, /ru/privacy/). It has the same header as the home page. */
public class PrivacyPage extends SitePage {

    public PrivacyPage(WebDriver driver, String baseUrl) {
        super(driver, baseUrl);
    }

    public PrivacyPage open(Language language) {
        openPath("/" + language.path() + "/privacy/");
        return this;
    }
}
