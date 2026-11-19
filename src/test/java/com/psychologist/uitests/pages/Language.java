package com.psychologist.uitests.pages;

/** A language of the site. {@link #path()} is the first part of its address and the value of the html "lang" attribute. */
public enum Language {
    UK("uk"),
    RU("ru");

    private final String path;

    Language(String path) {
        this.path = path;
    }

    public String path() {
        return path;
    }
}
