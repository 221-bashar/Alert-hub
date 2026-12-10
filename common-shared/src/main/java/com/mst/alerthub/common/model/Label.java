package com.mst.alerthub.common.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/** The 9 task labels, spelled exactly as in the CSV files (GitHub, Jira and ClickUp use the same values). */
public enum Label {
    BUG("bug"),
    DOCUMENTATION("documentation"),
    DUPLICATE("duplicate"),
    ENHANCEMENT("enhancement"),
    GOOD_FIRST_ISSUE("good_first_issue"),
    HELP_WANTED("help_wanted"),
    INVALID("invalid"),
    QUESTION("question"),
    WONTFIX("wontfix");

    private final String value;

    Label(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    /** Converts a CSV or JSON value such as "help_wanted" (any case) to a Label. */
    @JsonCreator
    public static Label fromValue(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Label is null");
        }
        String v = value.trim();
        for (Label label : values()) {
            if (label.value.equalsIgnoreCase(v) || label.name().equalsIgnoreCase(v)) {
                return label;
            }
        }
        throw new IllegalArgumentException("Unknown label: " + value);
    }
}
