package com.scavengerhunt;

import com.scavengerhunt.command.HuntCommand;
import com.scavengerhunt.data.DataManager;
import com.scavengerhunt.data.HuntLoader;
import com.scavengerhunt.hunt.HuntManager;
import com.scavengerhunt.listener.TreasureListener;
import org.bukkit.plugin.java.JavaPlugin;
import com.scavengerhunt.chatgame.CompassTracker;
import com.scavengerhunt.listener.CompassProtectionListener;
import com.scavengerhunt.command.HuntTabCompleter;

public class ScavengerHunt extends JavaPlugin {

    private HuntManager huntManager;
    private DataManager dataManager;
    private HuntLoader huntLoader;

    @Override
    public void onEnable() {

        // -------------------------
        // Data manager
        // -------------------------

        this.dataManager =
                new DataManager(this);

        dataManager.getItemsFolder();
        dataManager.getMessagesFolder();
        dataManager.getChatGamesFolder();

        // -------------------------
        // Default files
        // -------------------------

        dataManager.saveDefaultItem(
                "voidsartifact.yml"
        );

        dataManager.saveDefaultMessage(
                "voidsartifactmessages.yml"
        );

        dataManager.saveDefaultChatGame(
                "chatgames.yml"
        );

        CompassTracker.initialize(this);

        // -------------------------
        // Hunt manager
        // -------------------------

        this.huntManager =
                new HuntManager(
                        this,
                        new com.scavengerhunt.chatgame.ChatGameLoader(this)
                                .load("chatgames.yml")
                );

        // -------------------------
        // Hunt loader
        // -------------------------

        this.huntLoader =
                new HuntLoader(
                        this,
                        huntManager
                );

        huntLoader.loadHunts();

        // -------------------------
        // Treasure listener
        // -------------------------

        getServer()
                .getPluginManager()
                .registerEvents(
                        new TreasureListener(
                                this,
                                huntManager
                        ),
                        this
                );

        getServer()
             .getPluginManager()
                 .registerEvents(
                  new CompassProtectionListener(),
                  this
        );        

        // -------------------------
        // Commands
        // -------------------------

        if (getCommand("hunt") != null) {

    HuntCommand huntCommand =
            new HuntCommand(
                    this,
                    huntManager,
                    huntLoader
            );

    getCommand("hunt").setExecutor(
            huntCommand
    );

    getCommand("hunt").setTabCompleter(
            new HuntTabCompleter(
                    huntManager
            )
    );
}

        getLogger().info(
                "ScavengerHunt has been enabled."
        );
    }

    @Override
    public void onDisable() {

        if (huntManager != null) {
            huntManager.shutdown();
        }

        getLogger().info(
                "ScavengerHunt has been disabled."
        );
    }

    // -------------------------
    // Accessors
    // -------------------------

    public HuntManager getHuntManager() {
        return huntManager;
    }

    public DataManager getDataManager() {
        return dataManager;
    }

    public com.scavengerhunt.chatgame.ChatGameManager
    getChatGameManager() {

        if (huntManager == null) {
            return null;
        }

        return huntManager.getChatGameManager();
    }
}