package com.scavengerhunt.hunt;

import com.scavengerhunt.chatgame.ChatGameCompass;
import com.scavengerhunt.chatgame.ChatGameManager;
import com.scavengerhunt.chatgame.ChatGameScheduler;
import com.scavengerhunt.clue.ClueSelector;
import com.scavengerhunt.message.MessageFormatter;
import com.scavengerhunt.scheduler.ClueScheduler;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;

import org.bukkit.plugin.java.JavaPlugin;

public class HuntController {

    private final JavaPlugin plugin;
    private final Hunt hunt;

    private final ClueScheduler clueScheduler;
    private final ChatGameScheduler chatGameScheduler;

    /*
     * Message formatter used for player-facing
     * hunt announcements.
     */
    private final MessageFormatter messageFormatter;

    /*
     * Automatic stage-shift timer.
     *
     * Only used when the hunt is configured
     * with:
     *
     * stage-shift: timer
     */
    private ScheduledTask stageShiftTask;

    public HuntController(
            JavaPlugin plugin,
            Hunt hunt,
            ClueSelector clueSelector,
            MessageFormatter messageFormatter,
            ChatGameManager chatGameManager,
            ChatGameCompass chatGameCompass
    ) {

        this.plugin = plugin;
        this.hunt = hunt;

        /*
         * Store the message formatter so this
         * controller can announce stage changes.
         */
        this.messageFormatter = messageFormatter;

        /*
         * The clue scheduler notifies this controller
         * whenever a clue has successfully been sent.
         *
         * This allows CLUES stage shifting to be
         * controlled by the HuntController.
         */
        this.clueScheduler =
                new ClueScheduler(
                        plugin,
                        clueSelector,
                        messageFormatter,
                        this::checkClueStageShift
                );

        /*
         * Chat-game scheduler.
         */
        this.chatGameScheduler =
                new ChatGameScheduler(
                        plugin,
                        chatGameManager
                );

        /*
         * Register this hunt's chat-game scheduler.
         */
        chatGameManager.registerScheduler(
                hunt.getId(),
                chatGameScheduler
        );
    }

    public Hunt getHunt() {
        return hunt;
    }

    // =========================================================
    // HUNT LIFECYCLE
    // =========================================================

    public void start() {

        /*
         * Do not start an already-running hunt.
         */
        if (hunt.getState() == HuntState.ACTIVE) {
            return;
        }

        HuntStage stage =
                hunt.getCurrentStage();

        /*
         * A hunt cannot start without a stage.
         */
        if (stage == null) {

            plugin.getLogger().warning(
                    "Cannot start hunt '" +
                            hunt.getId() +
                            "' because it has no current stage."
            );

            return;
        }

        /*
         * Mark the hunt as active.
         */
        hunt.setState(
                HuntState.ACTIVE
        );

        /*
         * Reset runtime data for the stage.
         */
        hunt.resetCluesSentThisStage();

        stage.resetUsedClues();

        hunt.setStageStartedAt(
                System.currentTimeMillis()
        );

        /*
         * Start clue scheduler.
         */
        clueScheduler.start(hunt);

        /*
         * Start chat-game scheduler.
         */
        chatGameScheduler.start(hunt);

        /*
         * Start automatic stage progression
         * if configured.
         */
        startAutomaticStageShift();

        plugin.getLogger().info(
                "Hunt '" +
                        hunt.getId() +
                        "' started."
        );
    }

    public void stop() {

        /*
         * Nothing to stop if the hunt is already
         * inactive.
         */
        if (hunt.getState() == HuntState.INACTIVE) {
            return;
        }

        /*
         * Cancel automatic stage shifting.
         */
        stopAutomaticStageShift();

        /*
         * Mark hunt inactive.
         */
        hunt.setState(
                HuntState.INACTIVE
        );

        /*
         * Stop schedulers.
         */
        clueScheduler.stop();
        chatGameScheduler.stop();

        /*
         * Clear stage start timestamp.
         */
        hunt.setStageStartedAt(0);

        plugin.getLogger().info(
                "Hunt '" +
                        hunt.getId() +
                        "' stopped."
        );
    }

    public void complete() {

        /*
         * If the hunt is already inactive,
         * there is nothing to complete.
         */
        if (hunt.getState() == HuntState.INACTIVE) {
            return;
        }

        /*
         * The hunt is finished.
         *
         * Cancel every future automatic
         * stage-shift task.
         */
        stopAutomaticStageShift();

        /*
         * Stop all schedulers.
         */
        clueScheduler.stop();
        chatGameScheduler.stop();

        /*
         * Mark hunt completed.
         */
        hunt.setState(
                HuntState.COMPLETED
        );

        hunt.setStageStartedAt(0);

        plugin.getLogger().info(
                "Hunt '" +
                        hunt.getId() +
                        "' completed."
        );
    }

    public boolean isRunning() {

        return hunt.getState() ==
                HuntState.ACTIVE;
    }

    // =========================================================
    // AUTOMATIC STAGE SHIFTING
    // =========================================================

    /**
     * Starts automatic stage progression.
     *
     * MANUAL:
     * No automatic progression.
     *
     * TIMER:
     * The next stage starts after the configured
     * stage-shift-timer.
     *
     * CLUES:
     * The next stage starts after the configured
     * number of clues have been successfully sent.
     */
    private void startAutomaticStageShift() {

        /*
         * Always cancel an existing task first.
         *
         * This prevents duplicate timers.
         */
        stopAutomaticStageShift();

        /*
         * Only running hunts may automatically
         * progress.
         */
        if (!isRunning()) {
            return;
        }

        StageShiftMode mode =
                hunt.getStageShiftMode();

        // -----------------------------------------------------
        // MANUAL
        // -----------------------------------------------------

        /*
         * Manual mode requires:
         *
         * /hunt nextstage <hunt>
         */
        if (mode == StageShiftMode.MANUAL) {
            return;
        }

        // -----------------------------------------------------
        // CLUES
        // -----------------------------------------------------

        /*
         * CLUES mode is handled by the callback
         * from ClueScheduler.
         */
        if (mode == StageShiftMode.CLUES) {
            return;
        }

        // -----------------------------------------------------
        // TIMER
        // -----------------------------------------------------

        if (mode == StageShiftMode.TIMER) {

            long delayMillis =
                    hunt.getStageShiftTimerMillis();

            /*
             * Invalid timer.
             */
            if (delayMillis <= 0) {

                plugin.getLogger().warning(
                        "Cannot start automatic stage shift " +
                                "for hunt '" +
                                hunt.getId() +
                                "' because the timer is invalid."
                );

                return;
            }

            long delayTicks =
                    millisToTicks(delayMillis);

            /*
             * Schedule the stage change.
             *
             * Canvas/Folia-compatible global scheduler.
             */
            stageShiftTask =
                    plugin.getServer()
                            .getGlobalRegionScheduler()
                            .runDelayed(
                                    plugin,
                                    scheduledTask -> {

                                        /*
                                         * The scheduled task has now
                                         * executed, so clear the
                                         * reference.
                                         */
                                        stageShiftTask = null;

                                        /*
                                         * Hunt may have been stopped
                                         * while the timer was waiting.
                                         */
                                        if (!isRunning()) {
                                            return;
                                        }

                                        /*
                                         * Attempt to move to the
                                         * next stage.
                                         */
                                        boolean advanced =
                                                advanceStage();

                                        /*
                                         * No next stage means this
                                         * hunt is already at its
                                         * final stage.
                                         */
                                        if (!advanced) {

                                            plugin.getLogger().info(
                                                    "Hunt '" +
                                                            hunt.getId() +
                                                            "' reached its final stage."
                                            );
                                        }
                                    },
                                    delayTicks
                            );
        }
    }

    /**
     * Stops the currently scheduled automatic
     * stage-shift task.
     */
    private void stopAutomaticStageShift() {

        if (stageShiftTask != null) {

            stageShiftTask.cancel();

            stageShiftTask = null;
        }
    }

    // =========================================================
    // CLUE-BASED STAGE SHIFTING
    // =========================================================

    /**
     * Called by ClueScheduler whenever a clue has
     * successfully been broadcast.
     *
     * This is only relevant when:
     *
     * stage-shift: clues
     */
    private void checkClueStageShift() {

        /*
         * Hunt must still be running.
         */
        if (!isRunning()) {
            return;
        }

        /*
         * Only CLUES mode uses this callback.
         */
        if (hunt.getStageShiftMode() !=
                StageShiftMode.CLUES) {

            return;
        }

        int requiredClues =
                hunt.getStageShiftClues();

        /*
         * Invalid configuration.
         */
        if (requiredClues <= 0) {
            return;
        }

        /*
         * Not enough clues have been sent yet.
         */
        if (hunt.getCluesSentThisStage() <
                requiredClues) {

            return;
        }

        /*
         * Required number of clues has been
         * reached.
         */
        boolean advanced =
                advanceStage();

        /*
         * If there is no next stage, the hunt
         * has reached its final stage.
         */
        if (!advanced) {

            plugin.getLogger().info(
                    "Hunt '" +
                            hunt.getId() +
                            "' reached its final stage."
            );
        }
    }

    // =========================================================
    // STAGE PROGRESSION
    // =========================================================

    /**
     * Advances the hunt to the next configured stage.
     *
     * Returns true if the stage was changed.
     * Returns false if there is no next stage.
     */
    public boolean advanceStage() {

        HuntStage currentStage =
                hunt.getCurrentStage();

        /*
         * No current stage.
         */
        if (currentStage == null) {
            return false;
        }

        HuntStage nextStage = null;

        boolean foundCurrent = false;

        /*
         * Hunt stages are stored in insertion order.
         *
         * Find the stage immediately following
         * the current stage.
         */
        for (HuntStage stage :
                hunt.getStages()) {

            if (foundCurrent) {

                nextStage = stage;

                break;
            }

            if (stage == currentStage) {

                foundCurrent = true;
            }
        }

        /*
         * There is no stage after the current one.
         */
        if (nextStage == null) {

            stopAutomaticStageShift();

            return false;
        }

        /*
         * Cancel the previous stage's automatic
         * timer before switching stages.
         */
        stopAutomaticStageShift();

        /*
         * Change current stage.
         */
        hunt.setCurrentStage(
                nextStage
        );

        /*
         * Reset clue count for the new stage.
         */
        hunt.resetCluesSentThisStage();

        /*
         * Reset the new stage's clue usage cycle.
         */
        nextStage.resetUsedClues();

        /*
         * Reset stage start timestamp.
         */
        hunt.setStageStartedAt(
                System.currentTimeMillis()
        );

        /*
         * If the hunt is still running, restart
         * both schedulers using the new stage's
         * configuration.
         */
        if (isRunning()) {

            clueScheduler.restart(hunt);

            chatGameScheduler.restart(hunt);

            /*
             * Restart automatic stage shifting.
             *
             * This is especially important for TIMER
             * mode because every stage gets its own
             * timer.
             */
            startAutomaticStageShift();
        }

        /*
         * Announce the stage transition to all
         * currently online players.
         *
         * The final stage receives the special
         * final-stage announcement.
         */
        if ("finalstage".equalsIgnoreCase(
                nextStage.getId()
        )) {

            messageFormatter.broadcastFinalStage(
                    hunt,
                    nextStage
            );

        } else {

            messageFormatter.broadcastStageChange(
                    hunt,
                    nextStage
            );
        }

        /*
         * Log the stage transition.
         */
        plugin.getLogger().info(
                "Hunt '" +
                        hunt.getId() +
                        "' advanced from stage '" +
                        currentStage.getId() +
                        "' to stage '" +
                        nextStage.getId() +
                        "'."
        );

        return true;
    }

    // =========================================================
    // ACCESSORS
    // =========================================================

    public ClueScheduler getClueScheduler() {

        return clueScheduler;
    }

    public ChatGameScheduler getChatGameScheduler() {

        return chatGameScheduler;
    }

    // =========================================================
    // UTILITIES
    // =========================================================

    /**
     * Converts milliseconds to Bukkit ticks.
     *
     * Rounds upward so a configured duration
     * is never shortened.
     */
    private long millisToTicks(long millis) {

        return Math.max(
                1,
                (millis + 49) / 50
        );
    }
}