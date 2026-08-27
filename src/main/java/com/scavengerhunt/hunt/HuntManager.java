package com.scavengerhunt.hunt;

import com.scavengerhunt.chatgame.ChatGameCompass;
import com.scavengerhunt.chatgame.ChatGameListener;
import com.scavengerhunt.chatgame.ChatGameManager;
import com.scavengerhunt.chatgame.ChatGameSet;
import com.scavengerhunt.clue.ClueSelector;
import com.scavengerhunt.message.MessageFormatter;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class HuntManager {

    private final JavaPlugin plugin;

    private final ClueSelector clueSelector;
    private final MessageFormatter messageFormatter;

    private final ChatGameManager chatGameManager;
    private final ChatGameCompass chatGameCompass;

    private final Map<String, Hunt> hunts =
            new HashMap<>();

    private final Map<String, HuntController> controllers =
            new HashMap<>();

    public HuntManager(
            JavaPlugin plugin,
            ChatGameSet chatGameSet
    ) {

        this.plugin = plugin;

        this.clueSelector =
                new ClueSelector();

        this.messageFormatter =
                new MessageFormatter();

        /*
         * One global chat-game manager.
         *
         * All hunts share the same question
         * usage cycles.
         */
        this.chatGameManager =
                new ChatGameManager(
                        plugin,
                        chatGameSet
                );

        /*
         * One global compass manager.
         */
        this.chatGameCompass =
                new ChatGameCompass(
                        plugin
                );

        /*
         * One global listener.
         *
         * The listener uses the manager to determine
         * which active chat-game should receive
         * player answers.
         */
        plugin.getServer()
                .getPluginManager()
                .registerEvents(
                        new ChatGameListener(
                                chatGameManager
                        ),
                        plugin
                );
    }

    // -------------------------
    // Hunt registration
    // -------------------------

    public void registerHunt(
            Hunt hunt
    ) {

        if (hunt == null) {
            return;
        }

        String huntId =
                hunt.getId();

        /*
         * If this hunt already exists, remove
         * its old controller first.
         */
        HuntController oldController =
                controllers.remove(huntId);

        if (oldController != null) {

            oldController.stop();

            chatGameManager
                    .unregisterController(
                            oldController
                    );
        }

        /*
         * Register the hunt.
         */
        hunts.put(
                huntId,
                hunt
        );

        /*
         * Create the controller for this hunt.
         */
        HuntController controller =
                new HuntController(
                        plugin,
                        hunt,
                        clueSelector,
                        messageFormatter,
                        chatGameManager,
                        chatGameCompass
                );

        controllers.put(
                huntId,
                controller
        );

        /*
         * Tell the ChatGameManager about this
         * hunt's controller.
         */
        chatGameManager.registerController(
                controller
        );
    }

    // -------------------------
    // Hunt lookup
    // -------------------------

    public Hunt getHunt(
            String id
    ) {
        if (id == null) {
            return null;
        }

        return hunts.get(id);
    }

    public HuntController getController(
            String id
    ) {
        if (id == null) {
            return null;
        }

        return controllers.get(id);
    }

    public Collection<Hunt> getHunts() {
        return hunts.values();
    }

    public boolean hasHunt(
            String id
    ) {

        if (id == null) {
            return false;
        }

        return hunts.containsKey(id);
    }

    // -------------------------
    // Chat-game access
    // -------------------------

    public ChatGameManager getChatGameManager() {
        return chatGameManager;
    }

    public ChatGameCompass getChatGameCompass() {
        return chatGameCompass;
    }

    // -------------------------
    // Hunt removal
    // -------------------------

    public void removeHunt(
            String id
    ) {

        if (id == null) {
            return;
        }

        HuntController controller =
                controllers.remove(id);

        if (controller != null) {

            controller.stop();

            chatGameManager
                    .unregisterController(
                            controller
                    );
        }

        hunts.remove(id);
    }

    // -------------------------
    // Shutdown
    // -------------------------

    public void clear() {

        for (HuntController controller :
                controllers.values()) {

            controller.stop();

            chatGameManager
                    .unregisterController(
                            controller
                    );
        }

        controllers.clear();
        hunts.clear();
    }

    /**
     * Fully shuts down the hunt system.
     */
    public void shutdown() {

        clear();

        chatGameCompass.shutdown();
    }
}