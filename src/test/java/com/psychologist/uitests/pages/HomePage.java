package com.psychologist.uitests.pages;

import org.openqa.selenium.WebDriver;

/** The one-page home of the site, in one language. */
public class HomePage extends SitePage {

    public HomePage(WebDriver driver, String baseUrl) {
        super(driver, baseUrl);
    }

    public HomePage open(Language language) {
        openPath("/" + language.path() + "/");
        return this;
    }
}
