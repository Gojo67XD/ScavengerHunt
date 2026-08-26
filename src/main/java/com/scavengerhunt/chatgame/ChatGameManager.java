package com.scavengerhunt.chatgame;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ChatGameManager {

    private final ChatGameSet chatGameSet;

    /*
     * Each category has its own global usage cycle.
     */
    private final Set<ChatGame> usedTrivia;
    private final Set<ChatGame> usedFillInBlank;
    private final Set<ChatGame> usedUnscramble;
    private final Set<ChatGame> usedTypeSpeed;
    private final Set<ChatGame> usedMath;

    public ChatGameManager(
            ChatGameSet chatGameSet
    ) {

        this.chatGameSet = chatGameSet;

        this.usedTrivia = new HashSet<>();
        this.usedFillInBlank = new HashSet<>();
        this.usedUnscramble = new HashSet<>();
        this.usedTypeSpeed = new HashSet<>();
        this.usedMath = new HashSet<>();
    }

    public ChatGameSet getChatGameSet() {
        return chatGameSet;
    }

    // -------------------------
    // Question selection
    // -------------------------

    /**
     * Selects a random unused question from a category.
     *
     * When the entire category has been used,
     * its cycle is automatically reset and a new
     * question is selected.
     */
    public ChatGame selectRandom(
            String category
    ) {

        if (category == null ||
                chatGameSet == null) {

            return null;
        }

        List<ChatGame> available =
                getAvailableGames(category);

        if (available.isEmpty()) {

            /*
             * The entire category has been exhausted.
             * Reset that category's cycle.
             */
            resetCategory(category);

            available =
                    getAvailableGames(category);
        }

        if (available.isEmpty()) {
            return null;
        }

        Collections.shuffle(available);

        ChatGame selected =
                available.get(0);

        markUsed(
                selected,
                category
        );

        return selected;
    }

    /**
     * Gets all questions in a category that
     * have not yet been used in the current cycle.
     */
    private List<ChatGame> getAvailableGames(
            String category
    ) {

        List<ChatGame> allGames =
                getCategoryGames(category);

        Set<ChatGame> used =
                getUsedSet(category);

        List<ChatGame> available =
                new ArrayList<>();

        for (ChatGame game : allGames) {

            if (!used.contains(game)) {
                available.add(game);
            }
        }

        return available;
    }

    /**
     * Gets all questions belonging to a category.
     */
    private List<ChatGame> getCategoryGames(
            String category
    ) {

        return switch (
                category.toLowerCase()
        ) {

            case "trivia" ->
                    new ArrayList<>(
                            chatGameSet.getTrivia()
                    );

            case "fillinblank" ->
                    new ArrayList<>(
                            chatGameSet.getFillInBlank()
                    );

            case "unscramble" ->
                    new ArrayList<>(
                            chatGameSet.getUnscramble()
                    );

            case "typespeed" ->
                    new ArrayList<>(
                            chatGameSet.getTypeSpeed()
                    );

            case "math" ->
                    new ArrayList<>(
                            chatGameSet.getMath()
                    );

            default ->
                    new ArrayList<>();
        };
    }

    // -------------------------
    // Usage tracking
    // -------------------------

    public boolean isUsed(
            ChatGame game,
            String category
    ) {

        if (game == null ||
                category == null) {

            return false;
        }

        return getUsedSet(category)
                .contains(game);
    }

    public void markUsed(
            ChatGame game,
            String category
    ) {

        if (game == null ||
                category == null) {

            return;
        }

        getUsedSet(category)
                .add(game);
    }

    public void resetCategory(
            String category
    ) {

        if (category == null) {
            return;
        }

        getUsedSet(category)
                .clear();
    }

    public int getUsedCount(
            String category
    ) {

        if (category == null) {
            return 0;
        }

        return getUsedSet(category)
                .size();
    }

    public boolean isCategoryExhausted(
            String category
    ) {

        if (category == null ||
                chatGameSet == null) {

            return false;
        }

        int total =
                getCategorySize(category);

        if (total <= 0) {
            return false;
        }

        return getUsedCount(category) >= total;
    }

    // -------------------------
    // Internal helpers
    // -------------------------

    private Set<ChatGame> getUsedSet(
            String category
    ) {

        return switch (
                category.toLowerCase()
        ) {

            case "trivia" ->
                    usedTrivia;

            case "fillinblank" ->
                    usedFillInBlank;

            case "unscramble" ->
                    usedUnscramble;

            case "typespeed" ->
                    usedTypeSpeed;

            case "math" ->
                    usedMath;

            default ->
                    new HashSet<>();
        };
    }

    private int getCategorySize(
            String category
    ) {

        return switch (
                category.toLowerCase()
        ) {

            case "trivia" ->
                    chatGameSet.getTrivia().size();

            case "fillinblank" ->
                    chatGameSet.getFillInBlank().size();

            case "unscramble" ->
                    chatGameSet.getUnscramble().size();

            case "typespeed" ->
                    chatGameSet.getTypeSpeed().size();

            case "math" ->
                    chatGameSet.getMath().size();

            default ->
                    0;
        };
    }
}