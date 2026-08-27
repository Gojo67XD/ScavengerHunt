package com.scavengerhunt.hunt;

import com.scavengerhunt.chatgame.ChatGameCompass;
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
            ChatGameManager chatGameManager,
            ChatGameCompass chatGameCompass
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

        if (nextStage == null) {
            return false;
        }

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