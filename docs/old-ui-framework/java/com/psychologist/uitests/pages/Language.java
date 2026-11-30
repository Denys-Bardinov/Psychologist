package com.psychologist.uitests.pages;

/** Site languages. The language is the first part of the URL: /uk/, /ru/. */
public enum Language {
    UK("uk"), RU("ru");

    private final String path;

    Language(String path) {
        this.path = path;
    }

    public String path() {
        return path;
    }
}
