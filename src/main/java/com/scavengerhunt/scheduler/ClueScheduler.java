package com.scavengerhunt.scheduler;

import com.scavengerhunt.clue.Clue;
import com.scavengerhunt.clue.ClueSelector;
import com.scavengerhunt.hunt.Hunt;
import com.scavengerhunt.hunt.HuntStage;
import com.scavengerhunt.message.MessageFormatter;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

public class ClueScheduler {

    private final JavaPlugin plugin;
    private final ClueSelector clueSelector;
    private final MessageFormatter messageFormatter;

    private BukkitTask task;

    public ClueScheduler(
            JavaPlugin plugin,
            ClueSelector clueSelector,
            MessageFormatter messageFormatter
    ) {

        this.plugin = plugin;
        this.clueSelector = clueSelector;
        this.messageFormatter = messageFormatter;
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
                Math.max(
                        1,
                        delayMillis / 50
                );

        task = plugin.getServer()
                .getScheduler()
                .runTaskTimer(
                        plugin,
                        () -> sendClue(hunt),
                        delayTicks,
                        delayTicks
                );
    }

    /**
     * Sends the next clue for the hunt.
     */
    private void sendClue(Hunt hunt) {

        if (hunt.getState() == null ||
                !hunt.getState().name().equals("ACTIVE")) {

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

        hunt.incrementCluesSentThisStage();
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
     * Restarts the scheduler using the current stage's
     * clue timer.
     */
    public void restart(Hunt hunt) {

        stop();
        start(hunt);
    }

    public boolean isRunning() {
        return task != null;
    }
}
