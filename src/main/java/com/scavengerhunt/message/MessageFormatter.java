package com.scavengerhunt.message;

import com.scavengerhunt.clue.Clue;
import com.scavengerhunt.clue.ClueSet;
import com.scavengerhunt.hunt.Hunt;
import com.scavengerhunt.hunt.HuntStage;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;

import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

public class MessageFormatter {

    private final MiniMessage miniMessage;

    public MessageFormatter() {
        this.miniMessage =
                MiniMessage.miniMessage();
    }

    /**
     * Sends a bold clue to everyone currently online.
     */
    public void broadcastClue(
            ClueSet clueSet,
            Clue clue
    ) {

        if (clueSet == null ||
                clue == null) {

            return;
        }

        String linkingWord =
                clueSet.getLinkingWord();

        if (linkingWord == null ||
                linkingWord.isBlank()) {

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

    /**
     * Announces a normal stage transition.
     */
    public void broadcastStageChange(
        Hunt hunt,
        HuntStage stage
) {

    if (hunt == null ||
            stage == null) {

        return;
    }

    Component message =
            miniMessage.deserialize(
                    "<gray><b>The Hunt For " +
                            "<white>" +
                            escape(hunt.getDisplayName()) +
                            "</white> has advanced to " +
                            "<white>" +
                            escape(stage.getDisplayName()) +
                            "</white>!</b></gray>"
            );

    Bukkit.broadcast(message);

    playSoundToOnlinePlayers(
            Sound.ENTITY_WITHER_SPAWN,
            1.0f,
            1.0f
    );
}
   

    /**
     * Announces the beginning of the final stage.
     */
    public void broadcastFinalStage(
            Hunt hunt,
            HuntStage stage
    ) {

        if (hunt == null ||
                stage == null) {

            return;
        }

        Component message =
        miniMessage.deserialize(
                "<gold><b>The Hunt For " +
                        "<white>" +
                        escape(hunt.getDisplayName()) +
                        "</white> has advanced to " +
                        "Final Stage!</b></gold>"
        );

Bukkit.broadcast(message);

playSoundToOnlinePlayers(
        Sound.ENTITY_WITHER_SPAWN,
        1.0f,
        1.0f
);
    }

    /**
     * Plays a sound for every currently online player.
     */
    private void playSoundToOnlinePlayers(
            Sound sound,
            float volume,
            float pitch
    ) {

        for (Player player :
                Bukkit.getOnlinePlayers()) {

            player.playSound(
                    player.getLocation(),
                    sound,
                    volume,
                    pitch
            );
        }
    }

    /**
     * Escapes MiniMessage special characters
     * in configuration-provided stage names.
     */
    private String escape(
            String text
    ) {

        if (text == null) {
            return "";
        }

        return text
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }
}