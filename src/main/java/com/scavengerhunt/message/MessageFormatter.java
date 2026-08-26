package com.scavengerhunt.message;

import com.scavengerhunt.clue.Clue;
import com.scavengerhunt.clue.ClueSet;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;

public class MessageFormatter {

    private final MiniMessage miniMessage;

    public MessageFormatter() {
        this.miniMessage = MiniMessage.miniMessage();
    }

    /**
     * Sends a bold clue to everyone currently online.
     */
    public void broadcastClue(
            ClueSet clueSet,
            Clue clue
    ) {

        if (clueSet == null || clue == null) {
            return;
        }

        String linkingWord =
                clueSet.getLinkingWord();

        if (linkingWord == null || linkingWord.isBlank()) {
            linkingWord = "Clue";
        }

        Component linkingWordComponent =
                miniMessage.deserialize(
                        "<gray><b>" +
                                linkingWord +
                                "...</b>"
                );

        Component clueLabel =
                miniMessage.deserialize(
                        "<gray><b>Clue: </b>"
                );

        Component clueText =
                miniMessage.deserialize(
                        "<gray><b>" +
                                clue.getText() +
                                "</b>"
                );

        Component message =
                linkingWordComponent
                        .append(Component.newline())
                        .append(clueLabel)
                        .append(clueText);

        Bukkit.broadcast(message);
    }
}