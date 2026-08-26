package com.scavengerhunt.data;

import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public class DataManager {

    private final JavaPlugin plugin;

    public DataManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public File getItemsFolder() {
        return createFolder("items");
    }

    public File getMessagesFolder() {
        return createFolder("messages");
    }

    public File getChatGamesFolder() {
        return createFolder("chatgames");
    }

    private File createFolder(String name) {

        File folder =
                new File(plugin.getDataFolder(), name);

        if (!folder.exists()) {
            folder.mkdirs();
        }

        return folder;
    }

    public void saveDefaultItem(String fileName) {

        File destination =
                new File(getItemsFolder(), fileName);

        if (!destination.exists()) {

            plugin.saveResource(
                    "items/" + fileName,
                    false
            );
        }
    }

    public void saveDefaultMessage(String fileName) {

        File destination =
                new File(getMessagesFolder(), fileName);

        if (!destination.exists()) {

            plugin.saveResource(
                    "messages/" + fileName,
                    false
            );
        }
    }

    public void saveDefaultChatGame(String fileName) {

        File destination =
                new File(getChatGamesFolder(), fileName);

        if (!destination.exists()) {

            plugin.saveResource(
                    "chatgames/" + fileName,
                    false
            );
        }
    }
}