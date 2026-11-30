package com.psychologist.uitests.locators;

import org.openqa.selenium.By;

/**
 * Base file for all locators: the ones every page shares. Page and component locators live in their own
 * files next to this one and extend this class. Locators are XPath, built from data-* attributes and
 * classes, never from visible text (the text changes with the language).
 */
public abstract class BaseLocators {

    /** The root element of any page; its "lang" attribute holds the page language. */
    public static final By HTML = By.xpath("/html");
}
