package com.scavengerhunt.scheduler;

import com.scavengerhunt.clue.Clue;
import com.scavengerhunt.clue.ClueSelector;
import com.scavengerhunt.hunt.Hunt;
import com.scavengerhunt.hunt.HuntStage;
import com.scavengerhunt.hunt.HuntState;
import com.scavengerhunt.message.MessageFormatter;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.plugin.java.JavaPlugin;

public class ClueScheduler {

    private final JavaPlugin plugin;
    private final ClueSelector clueSelector;
    private final MessageFormatter messageFormatter;

    /*
     * Called after a clue has successfully
     * been broadcast.
     *
     * HuntController uses this for:
     *
     * stage-shift: clues
     */
    private final Runnable clueSentCallback;

    /*
     * Canvas/Folia-compatible scheduled task.
     */
    private ScheduledTask task;

    public ClueScheduler(
            JavaPlugin plugin,
            ClueSelector clueSelector,
            MessageFormatter messageFormatter,
            Runnable clueSentCallback
    ) {

        this.plugin = plugin;
        this.clueSelector = clueSelector;
        this.messageFormatter = messageFormatter;
        this.clueSentCallback = clueSentCallback;
    }

    /**
     * Starts the clue timer for a hunt.
     *
     * The first clue is sent only after the configured
     * clue-timer has elapsed.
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

        long delayMillis =
                stage.getClueTimerMillis();

        if (delayMillis <= 0) {

            plugin.getLogger().warning(
                    "Cannot start clue scheduler for hunt '" +
                            hunt.getId() +
                            "' because its clue-timer is invalid."
            );

            return;
        }

        long delayTicks =
                millisToTicks(delayMillis);

        /*
         * Canvas/Folia does not support the old
         * BukkitScheduler timer.
         *
         * Use the Global Region Scheduler because
         * clue broadcasts are server-wide operations.
         */
        task =
                plugin.getServer()
                        .getGlobalRegionScheduler()
                        .runAtFixedRate(
                                plugin,
                                scheduledTask -> {

                                    /*
                                     * Cancel automatically if the
                                     * hunt is no longer active.
                                     */
                                    if (hunt.getState() !=
                                            HuntState.ACTIVE) {

                                        scheduledTask.cancel();
                                        task = null;
                                        return;
                                    }

                                    sendClue(hunt);
                                },
                                delayTicks,
                                delayTicks
                        );
    }

    /**
     * Sends the next clue for the hunt.
     */
    private void sendClue(Hunt hunt) {

        if (hunt == null ||
                hunt.getState() != HuntState.ACTIVE) {

            return;
        }

        HuntStage stage =
                hunt.getCurrentStage();

        if (stage == null) {
            return;
        }

        Clue clue =
                clueSelector.selectClue(
                        hunt.getClueSet(),
                        stage
                );

        if (clue == null) {

            plugin.getLogger().warning(
                    "No clue available for hunt '" +
                            hunt.getId() +
                            "'."
            );

            return;
        }

        messageFormatter.broadcastClue(
                hunt.getClueSet(),
                clue
        );

        /*
         * Play the clue sound for everyone online.
         */
        for (org.bukkit.entity.Player player :
                plugin.getServer().getOnlinePlayers()) {

            player.playSound(
                    player.getLocation(),
                    org.bukkit.Sound.ENTITY_EXPERIENCE_ORB_PICKUP,
                    1.0f,
                    1.0f
            );
        }

        /*
         * IMPORTANT:
         * Increment the counter only after the clue
         * was successfully selected and broadcast.
         */
        hunt.incrementCluesSentThisStage();

        /*
         * Tell HuntController that a clue was sent.
         *
         * This allows CLUES stage shifting to happen
         * immediately when the configured limit is reached.
         */
        if (clueSentCallback != null) {
            clueSentCallback.run();
        }
    }

    /**
     * Stops the current clue scheduler.
     */
    public void stop() {

        if (task != null) {

            task.cancel();
            task = null;
        }
    }

    /**
     * Restarts the scheduler using the hunt's
     * current stage configuration.
     */
    public void restart(Hunt hunt) {

        stop();
        start(hunt);
    }

    public boolean isRunning() {
        return task != null;
    }

    /**
     * Converts milliseconds to Bukkit ticks,
     * rounding upward so the configured duration
     * is never shortened.
     */
    private long millisToTicks(long millis) {

        return Math.max(
                1,
                (millis + 49) / 50
        );
    }
}
