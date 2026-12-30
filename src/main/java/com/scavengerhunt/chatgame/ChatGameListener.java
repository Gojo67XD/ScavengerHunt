package com.scavengerhunt.chatgame;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class ChatGameListener implements Listener {

    private final ChatGameManager chatGameManager;
    private final JavaPlugin plugin;

    public ChatGameListener(
            ChatGameManager chatGameManager
    ) {

        this.chatGameManager =
                chatGameManager;

        if (chatGameManager != null) {
            this.plugin =
                    chatGameManager.getPlugin();
        } else {
            this.plugin = null;
        }
    }

    // =========================================================
    // CHAT EVENT
    // =========================================================

    /**
     * Handles player chat messages.
     *
     * AsyncPlayerChatEvent is fired asynchronously, so the
     * ChatGameManager must not be called directly from this
     * event if it performs Bukkit API operations.
     *
     * Canvas/Folia-compatible scheduling is therefore used
     * to move the answer handling onto the global region
     * scheduler.
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onChat(
            AsyncPlayerChatEvent event
    ) {

        if (event == null) {
            return;
        }

        if (chatGameManager == null) {
            return;
        }

        if (plugin == null) {
            return;
        }

        /*
         * Capture the required values before leaving
         * the asynchronous chat event.
         */
        String message =
                event.getMessage();

        var player =
                event.getPlayer();

        if (player == null) {
            return;
        }

        /*
         * Move answer processing to Canvas/Folia's
         * global region scheduler.
         */
        plugin.getServer()
                .getGlobalRegionScheduler()
                .run(
                        plugin,
                        scheduledTask -> {

                            /*
                             * The player may have disconnected
                             * before the scheduled task executes.
                             */
                            if (!player.isOnline()) {
                                return;
                            }

                            chatGameManager.handleAnswer(
                                    player,
                                    message
                            );
                        }
                );
    }
}
