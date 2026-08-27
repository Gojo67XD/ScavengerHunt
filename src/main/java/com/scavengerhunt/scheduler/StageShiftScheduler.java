package com.scavengerhunt.scheduler;

import com.scavengerhunt.hunt.Hunt;
import com.scavengerhunt.hunt.HuntController;
import com.scavengerhunt.hunt.HuntStage;
import com.scavengerhunt.hunt.StageShiftMode;
import com.scavengerhunt.hunt.HuntState;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

public class StageShiftScheduler {

    private final JavaPlugin plugin;
    private final HuntController controller;

    private BukkitTask task;

    public StageShiftScheduler(
            JavaPlugin plugin,
            HuntController controller
    ) {
        this.plugin = plugin;
        this.controller = controller;
    }

    /**
     * Starts automatic stage progression.
     *
     * MANUAL mode does not create a task.
     * TIMER mode waits for the configured timer.
     * CLUES mode checks the clue count periodically.
     */
    public void start() {

        stop();

        if (controller == null) {
            return;
        }

        Hunt hunt =
                controller.getHunt();

        if (hunt == null ||
                hunt.getState() != HuntState.ACTIVE) {
            return;
        }

        HuntStage stage =
                hunt.getCurrentStage();

        if (stage == null) {
            return;
        }

        StageShiftMode mode =
                hunt.getStageShiftMode();

        if (mode == null) {
            mode = StageShiftMode.MANUAL;
        }

        switch (mode) {

            case MANUAL -> {
                // Nothing to schedule.
            }

            case TIMER ->
                    startTimer(hunt);

            case CLUES ->
                    startClueCheck(hunt);
        }
    }

    /**
     * Starts the timer-based stage progression.
     */
    private void startTimer(Hunt hunt) {

        long duration =
                hunt.getStageShiftTimerMillis();

        if (duration <= 0) {

            plugin.getLogger().warning(
                    "Cannot start timer stage-shift for hunt '" +
                            hunt.getId() +
                            "' because the timer is invalid."
            );

            return;
        }

        long elapsed =
                System.currentTimeMillis()
                        - hunt.getStageStartedAt();

        long remaining =
                duration - elapsed;

        /*
         * If the stage has already exceeded its timer,
         * advance immediately.
         */
        if (remaining <= 0) {

            task =
                    plugin.getServer()
                            .getScheduler()
                            .runTask(
                                    plugin,
                                    this::advanceStage
                            );

            return;
        }

        task =
                plugin.getServer()
                        .getScheduler()
                        .runTaskLater(
                                plugin,
                                this::advanceStage,
                                millisToTicks(remaining)
                        );
    }

    /**
     * Starts periodic checking for clue-based
     * stage progression.
     */
    private void startClueCheck(Hunt hunt) {

        int requiredClues =
                hunt.getStageShiftClues();

        if (requiredClues <= 0) {

            plugin.getLogger().warning(
                    "Cannot start clue stage-shift for hunt '" +
                            hunt.getId() +
                            "' because stage-shift-clues is invalid."
            );

            return;
        }

        /*
         * Check once every second.
         *
         * Clues are sent by ClueScheduler, so there
         * is no need to modify the clue scheduler.
         */
        task =
                plugin.getServer()
                        .getScheduler()
                        .runTaskTimer(
                                plugin,
                                () -> checkClueProgress(
                                        requiredClues
                                ),
                                20L,
                                20L
                        );
    }

    /**
     * Checks whether enough clues have been sent
     * to advance the stage.
     */
    private void checkClueProgress(
            int requiredClues
    ) {

        Hunt hunt =
                controller.getHunt();

        if (hunt == null ||
                hunt.getState() != HuntState.ACTIVE) {

            stop();
            return;
        }

        if (hunt.getCluesSentThisStage() >=
                requiredClues) {

            advanceStage();
        }
    }

    /**
     * Advances the hunt to the next stage.
     */
    private void advanceStage() {

        stop();

        Hunt hunt =
                controller.getHunt();

        if (hunt == null ||
                hunt.getState() != HuntState.ACTIVE) {

            return;
        }

        HuntStage oldStage =
                hunt.getCurrentStage();

        if (oldStage == null) {
            return;
        }

        boolean advanced =
                controller.advanceStage();

        /*
         * If there is no next stage, the hunt is
         * already at its final stage.
         */
        if (!advanced) {

            plugin.getLogger().info(
                    "Hunt '" +
                            hunt.getId() +
                            "' reached its final stage '" +
                            oldStage.getId() +
                            "'."
            );

            return;
        }

        HuntStage newStage =
                hunt.getCurrentStage();

        if (newStage == null) {
            return;
        }

        plugin.getLogger().info(
                "Hunt '" +
                        hunt.getId() +
                        "' automatically advanced from stage '" +
                        oldStage.getId() +
                        "' to stage '" +
                        newStage.getId() +
                        "'."
        );
    }

    /**
     * Stops automatic stage progression.
     */
    public void stop() {

        if (task != null) {

            task.cancel();
            task = null;
        }
    }

    /**
     * Restarts automatic stage progression using
     * the hunt's current stage.
     */
    public void restart() {

        stop();
        start();
    }

    public boolean isRunning() {
        return task != null;
    }

    /**
     * Converts milliseconds to Bukkit ticks,
     * rounding upward so the configured time
     * is never shortened.
     */
    private long millisToTicks(long millis) {

        return Math.max(
                1,
                (millis + 49) / 50
        );
    }
}