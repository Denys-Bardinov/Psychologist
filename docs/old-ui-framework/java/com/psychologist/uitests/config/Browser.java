package com.psychologist.uitests.config;

import java.util.Locale;

/** Browsers the framework can start. */
public enum Browser {
    CHROME, FIREFOX, EDGE;

    public static Browser parse(String value) {
        try {
            return valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Unknown browser '" + value + "'. Use one of: chrome, firefox, edge.", e);
        }
    }
}
