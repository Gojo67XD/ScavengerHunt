package com.scavengerhunt.chatgame;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ChatGameSelector {

    private final Random random;

    public ChatGameSelector() {
        this.random = new Random();
    }

    /**
     * Selects one random unused ChatGame from
     * the requested category.
     *
     * If the category has exhausted its entire
     * question pool, that category is reset first.
     */
    public ChatGame select(
            ChatGameManager chatGameManager,
            String category
    ) {

        if (chatGameManager == null ||
                category == null ||
                category.isBlank()) {

            return null;
        }

        ChatGameSet chatGameSet =
                chatGameManager.getChatGameSet();

        if (chatGameSet == null) {
            return null;
        }

        List<ChatGame> games =
                getCategory(
                        chatGameSet,
                        category
                );

        if (games.isEmpty()) {
            return null;
        }

        /*
         * If every question in this category has
         * already been used, begin a new cycle.
         */
        if (chatGameManager.isCategoryExhausted(
                category
        )) {

            chatGameManager.resetCategory(
                    category
            );
        }

        /*
         * Find questions that are still available.
         */
        List<ChatGame> availableGames =
                new ArrayList<>();

        for (ChatGame game : games) {

            if (!chatGameManager.isUsed(
                    game,
                    category
            )) {

                availableGames.add(game);
            }
        }

        if (availableGames.isEmpty()) {
            return null;
        }

        /*
         * Pick one random available question.
         */
        ChatGame selected =
                availableGames.get(
                        random.nextInt(
                                availableGames.size()
                        )
                );

        /*
         * Immediately mark it globally used.
         *
         * This prevents another hunt from selecting
         * the same question.
         */
        chatGameManager.markUsed(
                selected,
                category
        );

        return selected;
    }

    /**
     * Returns the list belonging to a category.
     */
    private List<ChatGame> getCategory(
            ChatGameSet chatGameSet,
            String category
    ) {

        return switch (
                category.toLowerCase()
        ) {

            case "trivia" ->
                    chatGameSet.getTrivia();

            case "fillinblank" ->
                    chatGameSet.getFillInBlank();

            case "unscramble" ->
                    chatGameSet.getUnscramble();

            case "typespeed" ->
                    chatGameSet.getTypeSpeed();

            case "math" ->
                    chatGameSet.getMath();

            default ->
                    List.of();
        };
    }
}