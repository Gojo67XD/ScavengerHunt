package com.scavengerhunt.hunt;

import com.scavengerhunt.chatgame.ChatGameManager;
import com.scavengerhunt.chatgame.ChatGameScheduler;
import com.scavengerhunt.clue.ClueSelector;
import com.scavengerhunt.message.MessageFormatter;
import com.scavengerhunt.scheduler.ClueScheduler;

import org.bukkit.plugin.java.JavaPlugin;

public class HuntController {

    private final JavaPlugin plugin;
    private final Hunt hunt;

    private final ClueScheduler clueScheduler;
    private final ChatGameScheduler chatGameScheduler;

    public HuntController(
            JavaPlugin plugin,
            Hunt hunt,
            ClueSelector clueSelector,
            MessageFormatter messageFormatter,
            ChatGameManager chatGameManager
    ) {

        this.plugin = plugin;
        this.hunt = hunt;

        this.clueScheduler =
                new ClueScheduler(
                        plugin,
                        clueSelector,
                        messageFormatter
                );

        this.chatGameScheduler =
                new ChatGameScheduler(
                        plugin,
                        chatGameManager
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

        hunt.setState(HuntState.ACTIVE);

        hunt.resetCluesSentThisStage();

        /*
         * Start the current stage with fresh
         * clue cycles.
         */
        stage.resetUsedClues();

        hunt.setStageStartedAt(
                System.currentTimeMillis()
        );

        /*
         * Start the clue system.
         */
        clueScheduler.start(hunt);

        /*
         * Start the chat-game system.
         */
        chatGameScheduler.start(hunt);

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

        hunt.setState(HuntState.INACTIVE);

        /*
         * Stop both schedulers.
         */
        clueScheduler.stop();
        chatGameScheduler.stop();

        hunt.setStageStartedAt(0);

        plugin.getLogger().info(
                "Hunt '" +
                        hunt.getId() +
                        "' stopped."
        );
    }

    /**
     * Completes the hunt after a player finds
     * the configured treasure.
     *
     * This stops all active hunt systems and
     * prevents the treasure from being claimed
     * again.
     */
    public void complete() {

        if (hunt.getState() == HuntState.INACTIVE) {
            return;
        }

        /*
         * Stop both schedulers.
         */
        clueScheduler.stop();
        chatGameScheduler.stop();

        /*
         * Mark the hunt as inactive.
         */
        hunt.setState(HuntState.INACTIVE);

        /*
         * Clear stage runtime information.
         */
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
    // Stage progression
    // -------------------------

    /**
     * Attempts to advance the hunt to the next stage.
     *
     * @return true if the hunt advanced to another stage,
     * false if it was already on the final stage
     * or had no current stage.
     */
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
         * Already on the final stage.
         */
        if (nextStage == null) {
            return false;
        }

        /*
         * Switch stages.
         */
        hunt.setCurrentStage(nextStage);

        /*
         * Reset stage runtime information.
         */
        hunt.resetCluesSentThisStage();

        nextStage.resetUsedClues();

        hunt.setStageStartedAt(
                System.currentTimeMillis()
        );

        /*
         * Restart both schedulers so the new
         * stage's configuration is used.
         */
        if (isRunning()) {

            clueScheduler.restart(hunt);

            chatGameScheduler.restart(hunt);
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

    public ClueScheduler getClueScheduler() {
        return clueScheduler;
    }

    public ChatGameScheduler getChatGameScheduler() {
        return chatGameScheduler;
    }
}