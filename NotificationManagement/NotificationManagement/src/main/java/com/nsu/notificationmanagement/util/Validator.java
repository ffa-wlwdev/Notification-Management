package com.nsu.notificationmanagement.util;

public final class Validator {

    private Validator() { }

    // Returns the trimmed text, or throws if it is empty or too long
    public static String requireText(String fieldName, String value, int maxLength) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be empty.");
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLength) {
            throw new IllegalArgumentException(
                    fieldName + " must be at most " + maxLength + " characters.");
        }
        return trimmed;
    }
}