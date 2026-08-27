package com.scavengerhunt.chatgame;

import com.scavengerhunt.hunt.HuntController;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ChatGameManager {

    private final JavaPlugin plugin;
    private final ChatGameSet chatGameSet;

    /*
     * Each category has its own global usage cycle.
     */
    private final Set<ChatGame> usedTrivia;
    private final Set<ChatGame> usedFillInBlank;
    private final Set<ChatGame> usedUnscramble;
    private final Set<ChatGame> usedTypeSpeed;
    private final Set<ChatGame> usedMath;

    /*
     * Every hunt has its own ChatGameScheduler.
     */
    private final Map<String, ChatGameScheduler> schedulers;

    /*
     * Every hunt has its own controller.
     *
     * The controller owns the complete lifecycle
     * of that hunt.
     */
    private final Map<String, HuntController> controllers;

    public ChatGameManager(
            JavaPlugin plugin,
            ChatGameSet chatGameSet
    ) {

        this.plugin = plugin;
        this.chatGameSet = chatGameSet;

        this.usedTrivia =
                new HashSet<>();

        this.usedFillInBlank =
                new HashSet<>();

        this.usedUnscramble =
                new HashSet<>();

        this.usedTypeSpeed =
                new HashSet<>();

        this.usedMath =
                new HashSet<>();

        this.schedulers =
                new HashMap<>();

        this.controllers =
                new HashMap<>();
    }

    public JavaPlugin getPlugin() {
        return plugin;
    }

    public ChatGameSet getChatGameSet() {
        return chatGameSet;
    }

    // =====================================================
    // Controller registration
    // =====================================================

    /**
     * Registers the controller belonging to a hunt.
     */
    public void registerController(
            HuntController controller
    ) {

        if (controller == null ||
                controller.getHunt() == null) {

            return;
        }

        String huntId =
                controller.getHunt().getId();

        if (huntId == null ||
                huntId.isBlank()) {

            return;
        }

        controllers.put(
                huntId,
                controller
        );
    }

    /**
     * Removes a hunt controller.
     */
    public void unregisterController(
            HuntController controller
    ) {

        if (controller == null ||
                controller.getHunt() == null) {

            return;
        }

        String huntId =
                controller.getHunt().getId();

        if (huntId == null ||
                huntId.isBlank()) {

            return;
        }

        controllers.remove(
                huntId,
                controller
        );

        /*
         * The controller and its scheduler belong
         * to the same hunt, so remove the scheduler
         * as well.
         */
        unregisterScheduler(huntId);
    }

    /**
     * Gets the controller for a hunt.
     */
    public HuntController getController(
            String huntId
    ) {

        if (huntId == null ||
                huntId.isBlank()) {

            return null;
        }

        return controllers.get(huntId);
    }

    // =====================================================
    // Scheduler registration
    // =====================================================

    /**
     * Registers the ChatGameScheduler belonging
     * to a specific hunt.
     */
    public void registerScheduler(
            String huntId,
            ChatGameScheduler scheduler
    ) {

        if (huntId == null ||
                huntId.isBlank() ||
                scheduler == null) {

            return;
        }

        schedulers.put(
                huntId,
                scheduler
        );
    }

    /**
     * Removes the scheduler belonging
     * to a specific hunt.
     */
    public void unregisterScheduler(
            String huntId
    ) {

        if (huntId == null ||
                huntId.isBlank()) {

            return;
        }

        schedulers.remove(
                huntId
        );
    }

    /**
     * Gets the scheduler for a hunt.
     */
    public ChatGameScheduler getScheduler(
            String huntId
    ) {

        if (huntId == null ||
                huntId.isBlank()) {

            return null;
        }

        return schedulers.get(huntId);
    }

    // =====================================================
    // Answer handling
    // =====================================================

    /**
     * Checks every active hunt for a correct answer.
     *
     * The first scheduler whose active challenge
     * accepts the answer wins.
     *
     * @return true if the answer won a challenge.
     */
    public boolean handleAnswer(
            Player player,
            String message
    ) {

        if (player == null ||
                message == null) {

            return false;
        }

        /*
         * Make a copy so that a challenge winning
         * does not cause problems if the underlying
         * map changes during processing.
         */
        List<ChatGameScheduler> activeSchedulers =
                new ArrayList<>(
                        schedulers.values()
                );

        for (ChatGameScheduler scheduler :
                activeSchedulers) {

            if (scheduler == null) {
                continue;
            }

            if (!scheduler.hasActiveChallenge()) {
                continue;
            }

            if (scheduler.handleAnswer(
                    player,
                    message
            )) {

                return true;
            }
        }

        return false;
    }

    // =====================================================
    // Question selection
    // =====================================================

    /**
     * Selects a random unused question from a category.
     *
     * Each category has its own global usage cycle.
     *
     * When the entire category has been exhausted,
     * the category automatically starts a new cycle.
     */
    public ChatGame selectRandom(
            String category
    ) {

        if (category == null ||
                category.isBlank() ||
                chatGameSet == null) {

            return null;
        }

        String normalized =
                normalizeCategory(category);

        List<ChatGame> available =
                getAvailableGames(normalized);

        /*
         * If the entire category is exhausted,
         * start a new usage cycle.
         */
        if (available.isEmpty() &&
                getCategorySize(normalized) > 0) {

            resetCategory(normalized);

            available =
                    getAvailableGames(normalized);
        }

        if (available.isEmpty()) {
            return null;
        }

        Collections.shuffle(
                available
        );

        ChatGame selected =
                available.get(0);

        /*
         * Mark immediately so another hunt cannot
         * select the same question.
         */
        markUsed(
                selected,
                normalized
        );

        return selected;
    }

    private List<ChatGame> getAvailableGames(
            String category
    ) {

        List<ChatGame> allGames =
                getCategoryGames(category);

        Set<ChatGame> used =
                getUsedSet(category);

        List<ChatGame> available =
                new ArrayList<>();

        for (ChatGame game :
                allGames) {

            if (!used.contains(game)) {

                available.add(game);
            }
        }

        return available;
    }

    private List<ChatGame> getCategoryGames(
            String category
    ) {

        if (category == null ||
                chatGameSet == null) {

            return new ArrayList<>();
        }

        return switch (
                normalizeCategory(category)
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

    // =====================================================
    // Usage tracking
    // =====================================================

    public boolean isUsed(
            ChatGame game,
            String category
    ) {

        if (game == null ||
                category == null) {

            return false;
        }

        return getUsedSet(
                normalizeCategory(category)
        ).contains(game);
    }

    public void markUsed(
            ChatGame game,
            String category
    ) {

        if (game == null ||
                category == null) {

            return;
        }

        getUsedSet(
                normalizeCategory(category)
        ).add(game);
    }

    public void resetCategory(
            String category
    ) {

        if (category == null) {
            return;
        }

        getUsedSet(
                normalizeCategory(category)
        ).clear();
    }

    public int getUsedCount(
            String category
    ) {

        if (category == null) {
            return 0;
        }

        return getUsedSet(
                normalizeCategory(category)
        ).size();
    }

    public boolean isCategoryExhausted(
            String category
    ) {

        if (category == null ||
                chatGameSet == null) {

            return false;
        }

        String normalized =
                normalizeCategory(category);

        int total =
                getCategorySize(normalized);

        if (total <= 0) {
            return false;
        }

        return getUsedCount(normalized) >= total;
    }

    // =====================================================
    // Internal helpers
    // =====================================================

    private Set<ChatGame> getUsedSet(
            String category
    ) {

        if (category == null) {
            return new HashSet<>();
        }

        return switch (
                normalizeCategory(category)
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

        if (category == null ||
                chatGameSet == null) {

            return 0;
        }

        return switch (
                normalizeCategory(category)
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

    /**
     * Converts category names into the internal format.
     *
     * Examples:
     *
     * "Fill In Blank" -> "fillinblank"
     * "fill-in-blank" -> "fillinblank"
     * "fill_in_blank" -> "fillinblank"
     */
    private String normalizeCategory(
            String category
    ) {

        if (category == null) {
            return "";
        }

        return category
                .trim()
                .toLowerCase()
                .replace("-", "")
                .replace("_", "")
                .replace(" ", "");
    }
}