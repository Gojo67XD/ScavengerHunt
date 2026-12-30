package com.scavengerhunt.chatgame;

import com.scavengerhunt.hunt.Hunt;
import com.scavengerhunt.hunt.HuntStage;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ChatGameScheduler {

    private final JavaPlugin plugin;
    private final ChatGameManager chatGameManager;

    /*
     * Canvas/Folia-compatible global scheduler task.
     */
    private ScheduledTask task;

    private Hunt hunt;

    private ChatGameChallenge activeChallenge;

    private boolean warningActive;

    public ChatGameScheduler(
            JavaPlugin plugin,
            ChatGameManager chatGameManager
    ) {
        this.plugin = plugin;
        this.chatGameManager = chatGameManager;
    }

    /**
     * Starts the chat-game cycle for a hunt.
     */
    public void start(Hunt hunt) {

        stop();

        if (hunt == null) {
            return;
        }

        HuntStage stage =
                hunt.getCurrentStage();

        if (stage == null) {
            return;
        }

        long intervalMillis =
                stage.getChatGameIntervalMillis();

        if (intervalMillis <= 0) {

            plugin.getLogger().warning(
                    "Cannot start chat-game scheduler for hunt '" +
                            hunt.getId() +
                            "' because its chat-game interval is invalid."
            );

            return;
        }

        this.hunt = hunt;

        /*
         * The first warning happens after the
         * configured interval has elapsed.
         */
        scheduleNextWarning(intervalMillis);

        plugin.getLogger().info(
                "Chat-game scheduler started for hunt '" +
                        hunt.getId() +
                        "'."
        );
    }

    /**
     * Schedules the next warning.
     *
     * Uses Canvas/Folia's global region scheduler.
     */
    private void scheduleNextWarning(
            long delayMillis
    ) {

        cancelTask();

        long delayTicks =
                millisToTicks(delayMillis);

        task =
                plugin.getServer()
                        .getGlobalRegionScheduler()
                        .runDelayed(
                                plugin,
                                scheduledTask -> beginWarning(),
                                delayTicks
                        );
    }

    /**
     * Begins the warning phase.
     */
    private void beginWarning() {

        /*
         * The task has now executed.
         */
        task = null;

        if (!isHuntActive()) {
            return;
        }

        HuntStage stage =
                hunt.getCurrentStage();

        if (stage == null) {
            return;
        }

        ChatGame game =
                selectGame(
                        stage.getChatGameSelector()
                );

        if (game == null) {

            plugin.getLogger().warning(
                    "No chat-game question available for hunt '" +
                            hunt.getId() +
                            "'."
            );

            scheduleNextWarning(
                    stage.getChatGameIntervalMillis()
            );

            return;
        }

        activeChallenge =
                new ChatGameChallenge(game);

        warningActive = true;

        String linkingWord =
                hunt.getChatLinkingWord();

        if (linkingWord == null ||
                linkingWord.isBlank()) {

            linkingWord =
                    hunt.getDisplayName();
        }

        /*
         * Warning message.
         *
         * Yellow + bold.
         * Linking word is light purple.
         */
        Bukkit.broadcastMessage(
                ChatColor.YELLOW +
                        "" +
                        ChatColor.BOLD +
                        "A light shines through the sky, " +
                        "the challenge of " +
                        ChatColor.LIGHT_PURPLE +
                        ChatColor.BOLD +
                        capitalize(linkingWord) +
                        ChatColor.YELLOW +
                        ChatColor.BOLD +
                        " is about to begin."
        );

        /*
         * Warning sound.
         */
        for (Player player :
                plugin.getServer().getOnlinePlayers()) {

            player.playSound(
                    player.getLocation(),
                    Sound.BLOCK_BEACON_ACTIVATE,
                    1.0f,
                    1.0f
            );
        }

        long warnTime =
                stage.getChatGameWarnTimeMillis();

        if (warnTime <= 0) {
            beginChallenge();
            return;
        }

        task =
                plugin.getServer()
                        .getGlobalRegionScheduler()
                        .runDelayed(
                                plugin,
                                scheduledTask -> beginChallenge(),
                                millisToTicks(warnTime)
                        );
    }

    /**
     * Begins the actual ChatGame.
     */
    private void beginChallenge() {

        /*
         * The warning task has now executed.
         */
        task = null;

        if (!isHuntActive() ||
                activeChallenge == null) {

            return;
        }

        HuntStage stage =
                hunt.getCurrentStage();

        if (stage == null) {
            return;
        }

        warningActive = false;

        activeChallenge.start();

        ChatGame game =
                activeChallenge.getGame();

        /*
         * ChatGame title.
         */
        Bukkit.broadcastMessage(
                ChatColor.GOLD +
                        "" +
                        ChatColor.BOLD +
                        "ChatGame:"
        );

        /*
         * Category-specific question.
         */
        Bukkit.broadcastMessage(
                ChatColor.YELLOW +
                        "" +
                        ChatColor.BOLD +
                        getPrompt(game)
        );

        /*
         * ChatGame sound.
         */
        playSoundToEveryone(
                Sound.BLOCK_NOTE_BLOCK_PLING,
                1.0f,
                1.2f
        );

        long duration =
                stage.getChatGameDurationMillis();

        if (duration <= 0) {
            finishChallengeWithoutWinner();
            return;
        }

        task =
                plugin.getServer()
                        .getGlobalRegionScheduler()
                        .runDelayed(
                                plugin,
                                scheduledTask -> finishChallengeWithoutWinner(),
                                millisToTicks(duration)
                        );
    }

    /**
     * Creates the correct prompt for each
     * chat-game category.
     */
    private String getPrompt(
            ChatGame game
    ) {

        String question =
                game.getQuestion();

        String category =
                normalize(
                        game.getType()
                );

        return switch (category) {

            case "trivia" ->
                    "First to answer wins: " +
                            ChatColor.WHITE +
                            ChatColor.BOLD +
                            question;

            case "fillinblank" ->
                    "First to guess wins: " +
                            ChatColor.WHITE +
                            ChatColor.BOLD +
                            question;

            case "math" ->
                    "First to answer wins: " +
                            ChatColor.WHITE +
                            ChatColor.BOLD +
                            question;

            case "unscramble" ->
                    "First to Unshuffle wins: " +
                            ChatColor.WHITE +
                            ChatColor.BOLD +
                            question;

            case "typespeed" ->
                    "First to type wins: " +
                            ChatColor.WHITE +
                            ChatColor.BOLD +
                            question;

            default ->
                    "First to type wins: " +
                            ChatColor.WHITE +
                            ChatColor.BOLD +
                            question;
        };
    }

    /**
     * Called by ChatGameListener when a player
     * sends a chat message.
     *
     * @return true if this player won.
     */
    public boolean handleAnswer(
            Player player,
            String message
    ) {

        if (player == null ||
                message == null ||
                activeChallenge == null ||
                !activeChallenge.isActive()) {

            return false;
        }

        if (!isHuntActive()) {
            return false;
        }

        if (!activeChallenge.isCorrectAnswer(message)) {
            return false;
        }

        /*
         * Complete immediately so two players
         * cannot win the same challenge.
         */
        activeChallenge.complete();

        cancelTask();

        warningActive = false;

        handleWinner(player);

        return true;
    }

    /**
     * Handles the winning player.
     */
    private void handleWinner(
            Player player
    ) {

        if (hunt == null ||
                player == null) {

            return;
        }

        String linkingWord =
                hunt.getChatLinkingWord();

        if (linkingWord == null ||
                linkingWord.isBlank()) {

            linkingWord =
                    hunt.getDisplayName();
        }

        /*
         * Winner announcement.
         */
        Bukkit.broadcastMessage(
                ChatColor.GREEN +
                        "" +
                        ChatColor.BOLD +
                        player.getName() +
                        ChatColor.WHITE +
                        "" +
                        ChatColor.BOLD +
                        " has won the challenge of " +
                        ChatColor.LIGHT_PURPLE +
                        ChatColor.BOLD +
                        capitalize(linkingWord) +
                        ChatColor.WHITE +
                        ChatColor.BOLD +
                        "!"
        );

        /*
         * Winner sound.
         */
        playSoundToEveryone(
                Sound.ENTITY_PLAYER_LEVELUP,
                1.0f,
                1.0f
        );

        /*
         * Give the winning player the
         * hunt-specific tracking compass.
         */
        CompassTracker.giveCompass(
                plugin,
                player,
                hunt
        );

        HuntStage stage =
                hunt.getCurrentStage();

        if (stage == null) {
            return;
        }

        long gracePeriod =
                stage.getChatGameGracePeriodMillis();

        /*
         * Tell only the winner about the
         * compass duration.
         */
        sendCompassMessage(
                player,
                gracePeriod
        );

        CompassTracker.startTracking(
                plugin,
                player,
                hunt,
                gracePeriod
        );

        /*
         * Start the next chat-game cycle.
         */
        scheduleNextWarning(
                stage.getChatGameIntervalMillis()
        );
    }

    /**
     * Sends the private compass message
     * to the winning player.
     */
    private void sendCompassMessage(
            Player player,
            long durationMillis
    ) {

        String duration =
                formatDuration(
                        durationMillis
                );

        player.sendMessage(
                ChatColor.LIGHT_PURPLE +
                        "The compass points towards the treasure. " +
                        "Make your way towards it. " +
                        "You have " +
                        ChatColor.WHITE +
                        duration +
                        ChatColor.LIGHT_PURPLE +
                        "."
        );
    }

    /**
     * Formats the grace period into a
     * player-friendly value.
     */
    private String formatDuration(
            long millis
    ) {

        long totalSeconds =
                Math.max(
                        0,
                        millis / 1000
                );

        if (totalSeconds < 60) {

            return totalSeconds +
                    (totalSeconds == 1
                            ? " second"
                            : " seconds");
        }

        long minutes =
                totalSeconds / 60;

        long seconds =
                totalSeconds % 60;

        if (seconds == 0) {

            return minutes +
                    (minutes == 1
                            ? " minute"
                            : " minutes");
        }

        return minutes +
                (minutes == 1
                        ? " minute "
                        : " minutes ") +
                seconds +
                (seconds == 1
                        ? " second"
                        : " seconds");
    }

    /**
     * Called when the duration expires
     * without a correct answer.
     */
    private void finishChallengeWithoutWinner() {

        /*
         * The duration task has now executed.
         */
        task = null;

        if (activeChallenge != null) {
            activeChallenge.cancel();
        }

        activeChallenge = null;
        warningActive = false;

        if (!isHuntActive()) {
            return;
        }

        HuntStage stage =
                hunt.getCurrentStage();

        if (stage == null) {
            return;
        }

        String linkingWord =
                hunt.getChatLinkingWord();

        if (linkingWord == null ||
                linkingWord.isBlank()) {

            linkingWord =
                    hunt.getDisplayName();
        }

        /*
         * No-winner announcement.
         */
        Bukkit.broadcastMessage(
                ChatColor.RED +
                        "" +
                        ChatColor.BOLD +
                        "No one was able to win the challenge of " +
                        ChatColor.LIGHT_PURPLE +
                        ChatColor.BOLD +
                        capitalize(linkingWord) +
                        ChatColor.RED +
                        ChatColor.BOLD +
                        "."
        );

        /*
         * No-winner sound.
         */
        playSoundToEveryone(
                Sound.ENTITY_VILLAGER_NO,
                1.0f,
                1.0f
        );

        /*
         * Start the next ChatGame cycle.
         */
        scheduleNextWarning(
                stage.getChatGameIntervalMillis()
        );
    }

    /**
     * Selects a game according to the
     * stage selector.
     */
    private ChatGame selectGame(
            String selector
    ) {

        String normalized =
                normalize(selector);

        if (normalized.equals("random")) {

            String[] categories = {
                    "trivia",
                    "fillinblank",
                    "unscramble",
                    "typespeed",
                    "math"
            };

            List<String> shuffled =
                    new ArrayList<>(
                            Arrays.asList(categories)
                    );

            Collections.shuffle(shuffled);

            for (String category : shuffled) {

                ChatGame game =
                        chatGameManager
                                .selectRandom(category);

                if (game != null) {
                    return game;
                }
            }

            return null;
        }

        return chatGameManager.selectRandom(
                normalized
        );
    }

    /**
     * Plays a sound for every online player.
     */
    private void playSoundToEveryone(
            Sound sound,
            float volume,
            float pitch
    ) {

        for (Player player :
                Bukkit.getOnlinePlayers()) {

            player.playSound(
                    player.getLocation(),
                    sound,
                    volume,
                    pitch
            );
        }
    }

    /**
     * Stops the scheduler completely.
     */
    public void stop() {

        cancelTask();

        if (activeChallenge != null) {
            activeChallenge.cancel();
            activeChallenge = null;
        }

        warningActive = false;
        hunt = null;
    }

    /**
     * Restarts using the hunt's current stage.
     */
    public void restart(Hunt hunt) {

        stop();
        start(hunt);
    }

    public boolean isRunning() {
        return task != null;
    }

    public boolean hasActiveChallenge() {

        return activeChallenge != null &&
                activeChallenge.isActive();
    }

    public boolean isWarningActive() {
        return warningActive;
    }

    public Hunt getHunt() {
        return hunt;
    }

    private boolean isHuntActive() {

        return hunt != null &&
                hunt.getState() != null &&
                hunt.getState().name()
                        .equals("ACTIVE");
    }

    private void cancelTask() {

        if (task != null) {
            task.cancel();
            task = null;
        }
    }

    private long millisToTicks(
            long millis
    ) {

        return Math.max(
                1,
                (millis + 49) / 50
        );
    }

    private String normalize(
            String value
    ) {

        if (value == null) {
            return "";
        }

        return value
                .toLowerCase()
                .replace("-", "")
                .replace("_", "")
                .replace(" ", "")
                .trim();
    }

    private String capitalize(
            String value
    ) {

        if (value == null ||
                value.isBlank()) {

            return "";
        }

        return value.substring(0, 1)
                .toUpperCase() +
                value.substring(1);
    }
}

