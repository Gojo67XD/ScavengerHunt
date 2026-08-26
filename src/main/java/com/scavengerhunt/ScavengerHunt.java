package com.scavengerhunt;

import com.scavengerhunt.command.HuntCommand;
import com.scavengerhunt.data.DataManager;
import com.scavengerhunt.data.HuntLoader;
import com.scavengerhunt.hunt.HuntManager;
import org.bukkit.plugin.java.JavaPlugin;
import com.scavengerhunt.listener.TreasureListener;
import com.scavengerhunt.chatgame.ChatGameLoader;
import com.scavengerhunt.chatgame.ChatGameSet;
import com.scavengerhunt.chatgame.ChatGameSelector;
import com.scavengerhunt.chatgame.ChatGameManager;
import com.scavengerhunt.chatgame.ChatGameLoader;
import com.scavengerhunt.chatgame.ChatGameSet;

public class ScavengerHunt extends JavaPlugin {

    private HuntManager huntManager;
    private DataManager dataManager;
    private HuntLoader huntLoader;
    private ChatGameLoader chatGameLoader;
    private ChatGameSet chatGameSet;
    private ChatGameSelector chatGameSelector;
    private ChatGameManager chatGameManager;

    @Override
    public void onEnable() {

        ChatGameLoader chatGameLoader =
        new ChatGameLoader(this);

        ChatGameSet chatGameSet =
                 chatGameLoader.load(
                   "voidschallenges.yml"
        );

        this.huntManager =
              new HuntManager(
                  this,
                 chatGameSet
        );

        this.dataManager =
                new DataManager(this);

        dataManager.getItemsFolder();
        dataManager.getMessagesFolder();
        dataManager.getChatGamesFolder();

        dataManager.saveDefaultItem(
                "voidsartifact.yml"
        );

        dataManager.saveDefaultMessage(
                "voidsartifactmessages.yml"
        );
        
        dataManager.saveDefaultChatGame(
                "chatgames.yml"
        );

        this.huntLoader =
                new HuntLoader(
                        this,
                        huntManager
                );
        this.chatGameLoader =
                new ChatGameLoader(this);

        this.chatGameSet =
                chatGameLoader.load(
                "chatgames.yml"
                );
        this.chatGameSelector =
                new ChatGameSelector();
        this.chatGameManager =
                new ChatGameManager(
                     chatGameSet
        );        


        huntLoader.loadHunts();
        getServer().getPluginManager().registerEvents(
                new TreasureListener(
                  this,
                  huntManager
                ),
                this
        );

        getCommand("hunt").setExecutor(
                new HuntCommand(
                        this,
                        huntManager
                )
        );

        getLogger().info(
                "ScavengerHunt has been enabled."
        );
    }

    @Override
    public void onDisable() {

        getLogger().info(
                "ScavengerHunt has been disabled."
        );
    }

    public HuntManager getHuntManager() {
        return huntManager;
    }

    public DataManager getDataManager() {
        return dataManager;
    }
    public ChatGameSet getChatGameSet() {
    return chatGameSet;
    }
    public ChatGameLoader getChatGameLoader() {
    return chatGameLoader;
    }
    public ChatGameSelector getChatGameSelector() {
    return chatGameSelector;
    }
    public ChatGameManager getChatGameManager() {
    return chatGameManager;
    }
}