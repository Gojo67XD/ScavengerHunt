package com.scavengerhunt.util;

public final class TimeParser {

    private TimeParser() {
        // Utility class
    }

    public static long parseMillis(String value) {

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Time value cannot be empty.");
        }

        String input = value.trim().toLowerCase();

        try {

            if (input.endsWith("ms")) {
                return Long.parseLong(
                        input.substring(0, input.length() - 2)
                );
            }

            if (input.endsWith("s")) {
                return Long.parseLong(
                        input.substring(0, input.length() - 1)
                ) * 1000L;
            }

            if (input.endsWith("m")) {
                return Long.parseLong(
                        input.substring(0, input.length() - 1)
                ) * 60_000L;
            }

            if (input.endsWith("h")) {
                return Long.parseLong(
                        input.substring(0, input.length() - 1)
                ) * 3_600_000L;
            }

            if (input.endsWith("d")) {
                return Long.parseLong(
                        input.substring(0, input.length() - 1)
                ) * 86_400_000L;
            }

        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    "Invalid time value: " + value
            );
        }

        throw new IllegalArgumentException(
                "Unknown time unit in value: " + value
        );
    }
}