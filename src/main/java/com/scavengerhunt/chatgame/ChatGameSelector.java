package com.scavengerhunt.chatgame;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ChatGameSelector {

    private static final List<String> CATEGORIES =
            List.of(
                    "trivia",
                    "fillinblank",
                    "unscramble",
                    "typespeed",
                    "math"
            );

    /**
     * Selects a chat game according to the
     * requested selector.
     *
     * Supported selectors:
     *
     * random
     * trivia
     * fillinblank
     * unscramble
     * typespeed
     * math
     *
     * Random selection shuffles the category order
     * and tries each category until one can provide
     * a question.
     */
    public ChatGame select(
            ChatGameManager chatGameManager,
            String selector
    ) {

        if (chatGameManager == null) {
            return null;
        }

        String normalizedSelector =
                normalizeSelector(selector);

        if (normalizedSelector == null) {
            normalizedSelector = "random";
        }

        /*
         * Specific category.
         */
        if (!normalizedSelector.equals("random")) {

            return chatGameManager.selectRandom(
                    normalizedSelector
            );
        }

        /*
         * Random category.
         *
         * Shuffle categories so random does not
         * always favor the same category.
         */
        List<String> shuffled =
                new ArrayList<>(CATEGORIES);

        Collections.shuffle(shuffled);

        for (String category : shuffled) {

            ChatGame game =
                    chatGameManager.selectRandom(
                            category
                    );

            if (game != null) {
                return game;
            }
        }

        return null;
    }

    private String normalizeSelector(
            String selector
    ) {

        if (selector == null ||
                selector.isBlank()) {

            return "random";
        }

        String normalized =
                selector
                        .trim()
                        .toLowerCase()
                        .replace("-", "")
                        .replace("_", "")
                        .replace(" ", "");

        if (normalized.equals("random")) {
            return "random";
        }

        return switch (normalized) {

            case "trivia" ->
                    "trivia";

            case "fillinblank" ->
                    "fillinblank";

            case "unscramble" ->
                    "unscramble";

            case "typespeed" ->
                    "typespeed";

            case "math" ->
                    "math";

            default ->
                    null;
        };
    }
}