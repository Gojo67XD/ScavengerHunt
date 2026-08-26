package com.scavengerhunt.hunt;

public enum StageShiftMode {

    MANUAL,
    TIMER,
    CLUES;

    public static StageShiftMode fromString(String value) {

        if (value == null || value.isBlank()) {
            return MANUAL;
        }

        try {
            return StageShiftMode.valueOf(
                    value.trim().toUpperCase()
            );

        } catch (IllegalArgumentException exception) {

            throw new IllegalArgumentException(
                    "Unknown stage-shift mode: " + value
            );
        }
    }
}