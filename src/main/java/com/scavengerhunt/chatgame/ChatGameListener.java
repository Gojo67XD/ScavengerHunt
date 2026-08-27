package com.scavengerhunt.chatgame;

import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

public class ChatGameListener implements Listener {

    private final ChatGameManager chatGameManager;

    public ChatGameListener(
            ChatGameManager chatGameManager
    ) {
        this.chatGameManager =
                chatGameManager;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onChat(
            AsyncPlayerChatEvent event
    ) {

        if (chatGameManager == null) {
            return;
        }

        String message =
                event.getMessage();

        Bukkit.getScheduler()
                .runTask(
                        chatGameManager.getPlugin(),
                        () -> {

                            chatGameManager.handleAnswer(
                                    event.getPlayer(),
                                    message
                            );
                        }
                );
    }
}