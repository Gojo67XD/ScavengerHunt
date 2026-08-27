package com.scavengerhunt.chatgame;

import com.scavengerhunt.hunt.Hunt;
import org.bukkit.scheduler.BukkitTask;

public class ActiveChatGame {

    private final Hunt hunt;
    private final ChatGame game;
    private final String linkingWord;

    private boolean active;
    private BukkitTask expirationTask;

    public ActiveChatGame(
            Hunt hunt,
            ChatGame game,
            String linkingWord
    ) {
        this.hunt = hunt;
        this.game = game;
        this.linkingWord = linkingWord;

        this.active = false;
        this.expirationTask = null;
    }

    public Hunt getHunt() {
        return hunt;
    }

    public ChatGame getGame() {
        return game;
    }

    public String getLinkingWord() {
        return linkingWord;
    }

    public boolean isActive() {
        return active;
    }

    public void activate() {
        active = true;
    }

    public void deactivate() {
        active = false;
    }

    public BukkitTask getExpirationTask() {
        return expirationTask;
    }

    public void setExpirationTask(
            BukkitTask expirationTask
    ) {
        this.expirationTask = expirationTask;
    }

    public void cancelExpirationTask() {

        if (expirationTask != null) {
            expirationTask.cancel();
            expirationTask = null;
        }
    }
}