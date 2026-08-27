package com.scavengerhunt.hunt;

import com.scavengerhunt.chatgame.ChatGameCompass;
import com.scavengerhunt.chatgame.ChatGameManager;
import com.scavengerhunt.chatgame.ChatGameScheduler;
import com.scavengerhunt.clue.ClueSelector;
import com.scavengerhunt.message.MessageFormatter;
import com.scavengerhunt.scheduler.ClueScheduler;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

public class HuntController {

    private final JavaPlugin plugin;
    private final Hunt hunt;

    private final ClueScheduler clueScheduler;
    private final ChatGameScheduler chatGameScheduler;

    /*
     * Automatic stage-shift timer.
     *
     * Only used when the hunt is configured
     * with stage-shift: timer.
     */
    private BukkitTask stageShiftTask;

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
         * The clue scheduler notifies this controller
         * whenever a clue is successfully sent.
         *
         * This allows CLUES stage shifting to remain
         * controlled by the HuntController.
         */
        this.clueScheduler =
                new ClueScheduler(
                        plugin,
                        clueSelector,
                        messageFormatter,
                        this::checkClueStageShift
                );

        this.chatGameScheduler =
                new ChatGameScheduler(
                        plugin,
                        chatGameManager
                );

        chatGameManager.registerScheduler(
                hunt.getId(),
                chatGameScheduler
        );
    }

    public Hunt getHunt() {
        return hunt;
    }

    // -------------------------
    // Hunt lifecycle
    // -------------------------

    public void start() {

        if (hunt.getState() == HuntState.ACTIVE) {
            return;
        }

        HuntStage stage =
                hunt.getCurrentStage();

        if (stage == null) {

            plugin.getLogger().warning(
                    "Cannot start hunt '" +
                            hunt.getId() +
                            "' because it has no current stage."
            );

            return;
        }

        hunt.setState(
                HuntState.ACTIVE
        );

        hunt.resetCluesSentThisStage();

        stage.resetUsedClues();

        hunt.setStageStartedAt(
                System.currentTimeMillis()
        );

        clueScheduler.start(hunt);

        chatGameScheduler.start(hunt);

        /*
         * Start automatic stage shifting if
         * the hunt is configured to do so.
         */
        startAutomaticStageShift();

        plugin.getLogger().info(
                "Hunt '" +
                        hunt.getId() +
                        "' started."
        );
    }

    public void stop() {

        if (hunt.getState() == HuntState.INACTIVE) {
            return;
        }

        /*
         * Cancel any automatic stage-shift task.
         */
        stopAutomaticStageShift();

        hunt.setState(
                HuntState.INACTIVE
        );

        clueScheduler.stop();
        chatGameScheduler.stop();

        hunt.setStageStartedAt(0);

        plugin.getLogger().info(
                "Hunt '" +
                        hunt.getId() +
                        "' stopped."
        );
    }

    public void complete() {

        if (hunt.getState() == HuntState.INACTIVE) {
            return;
        }

        /*
         * The hunt is finished, so no future
         * automatic stage shift should occur.
         */
        stopAutomaticStageShift();

        clueScheduler.stop();
        chatGameScheduler.stop();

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
        return hunt.getState() == HuntState.ACTIVE;
    }

    // -------------------------
    // Automatic stage shifting
    // -------------------------

    /**
     * Starts the automatic stage-shift system
     * for the current stage.
     *
     * TIMER:
     * The next stage is reached after the configured
     * stage-shift-timer.
     *
     * CLUES:
     * The stage changes when the configured number
     * of clues has been sent.
     *
     * MANUAL:
     * Nothing is scheduled.
     */
    private void startAutomaticStageShift() {

        stopAutomaticStageShift();

        if (!isRunning()) {
            return;
        }

        StageShiftMode mode =
                hunt.getStageShiftMode();

        /*
         * MANUAL mode requires the command:
         *
         * /hunt nextstage <hunt>
         */
        if (mode == StageShiftMode.MANUAL) {
            return;
        }

        /*
         * CLUES mode is handled whenever
         * ClueScheduler sends a clue.
         */
        if (mode == StageShiftMode.CLUES) {
            return;
        }

        /*
         * TIMER mode.
         */
        if (mode == StageShiftMode.TIMER) {

            long delayMillis =
                    hunt.getStageShiftTimerMillis();

            if (delayMillis <= 0) {

                plugin.getLogger().warning(
                        "Cannot start automatic stage shift for hunt '" +
                                hunt.getId() +
                                "' because the timer is invalid."
                );

                return;
            }

            long delayTicks =
                    millisToTicks(delayMillis);

            stageShiftTask =
                    plugin.getServer()
                            .getScheduler()
                            .runTaskLater(
                                    plugin,
                                    () -> {

                                        stageShiftTask = null;

                                        if (!isRunning()) {
                                            return;
                                        }

                                        boolean advanced =
                                                advanceStage();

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
     * Stops the current automatic stage-shift task.
     */
    private void stopAutomaticStageShift() {

        if (stageShiftTask != null) {

            stageShiftTask.cancel();
            stageShiftTask = null;
        }
    }

    /**
     * Called by ClueScheduler whenever a clue
     * has successfully been broadcast.
     */
    private void checkClueStageShift() {

        if (!isRunning()) {
            return;
        }

        if (hunt.getStageShiftMode() !=
                StageShiftMode.CLUES) {

            return;
        }

        int requiredClues =
                hunt.getStageShiftClues();

        if (requiredClues <= 0) {
            return;
        }

        if (hunt.getCluesSentThisStage() <
                requiredClues) {

            return;
        }

        /*
         * The required number of clues has
         * now been sent.
         */
        boolean advanced =
                advanceStage();

        if (!advanced) {

            plugin.getLogger().info(
                    "Hunt '" +
                            hunt.getId() +
                            "' reached its final stage."
            );
        }
    }

    // -------------------------
    // Stage progression
    // -------------------------

    public boolean advanceStage() {

        HuntStage currentStage =
                hunt.getCurrentStage();

        if (currentStage == null) {
            return false;
        }

        HuntStage nextStage = null;

        boolean foundCurrent = false;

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
         * Stop the previous stage's automatic
         * timer before changing stages.
         */
        stopAutomaticStageShift();

        hunt.setCurrentStage(
                nextStage
        );

        hunt.resetCluesSentThisStage();

        nextStage.resetUsedClues();

        hunt.setStageStartedAt(
                System.currentTimeMillis()
        );

        if (isRunning()) {

            clueScheduler.restart(hunt);

            chatGameScheduler.restart(hunt);

            /*
             * Start the automatic stage-shift
             * system for the new stage.
             *
             * This matters especially for TIMER mode,
             * because every stage gets its own timer.
             */
            startAutomaticStageShift();
        }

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

    // -------------------------
    // Accessors
    // -------------------------

    public ClueScheduler getClueScheduler() {
        return clueScheduler;
    }

    public ChatGameScheduler getChatGameScheduler() {
        return chatGameScheduler;
    }

    // -------------------------
    // Utilities
    // -------------------------

    private long millisToTicks(long millis) {

        return Math.max(
                1,
                (millis + 49) / 50
        );
    }
}