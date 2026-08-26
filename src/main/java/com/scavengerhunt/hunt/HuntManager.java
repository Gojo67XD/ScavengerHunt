package com.scavengerhunt.hunt;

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

        this.chatGameManager =
                new ChatGameManager(
                        chatGameSet
                );
    }

    public void registerHunt(Hunt hunt) {

        hunts.put(
                hunt.getId(),
                hunt
        );

        controllers.put(
                hunt.getId(),
                new HuntController(
                        plugin,
                        hunt,
                        clueSelector,
                        messageFormatter,
                        chatGameManager
                )
        );
    }

    public Hunt getHunt(String id) {
        return hunts.get(id);
    }

    public HuntController getController(String id) {
        return controllers.get(id);
    }

    public Collection<Hunt> getHunts() {
        return hunts.values();
    }

    public boolean hasHunt(String id) {
        return hunts.containsKey(id);
    }

    public ChatGameManager getChatGameManager() {
        return chatGameManager;
    }

    public void removeHunt(String id) {

        HuntController controller =
                controllers.remove(id);

        if (controller != null &&
                controller.isRunning()) {

            controller.stop();
        }

        hunts.remove(id);
    }

    public void clear() {

        for (HuntController controller :
                controllers.values()) {

            if (controller.isRunning()) {
                controller.stop();
            }
        }

        controllers.clear();
        hunts.clear();
    }
}