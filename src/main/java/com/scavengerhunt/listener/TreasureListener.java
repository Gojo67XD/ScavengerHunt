package com.scavengerhunt.listener;

import com.scavengerhunt.ScavengerHunt;
import com.scavengerhunt.hunt.Hunt;
import com.scavengerhunt.hunt.HuntController;
import com.scavengerhunt.hunt.HuntManager;
import com.scavengerhunt.hunt.TreasureLocation;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;

public class TreasureListener implements Listener {

    private final ScavengerHunt plugin;
    private final HuntManager huntManager;

    public TreasureListener(
            ScavengerHunt plugin,
            HuntManager huntManager
    ) {
        this.plugin = plugin;
        this.huntManager = huntManager;
    }

    @EventHandler
    public void onPlayerInteract(
            PlayerInteractEvent event
    ) {

        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        Block block = event.getClickedBlock();

        if (block == null) {
            return;
        }

        /*
         * The developer places a lever manually.
         */
        if (block.getType() != Material.LEVER) {
            return;
        }

        Player player = event.getPlayer();

        /*
         * Treasure detection remains active during
         * every stage of the hunt.
         */
        for (Hunt hunt : huntManager.getHunts()) {

            if (hunt.getState() !=
                    com.scavengerhunt.hunt.HuntState.ACTIVE) {
                continue;
            }

            if (!hunt.hasTreasureLocation()) {
                continue;
            }

            TreasureLocation treasure =
                    hunt.getTreasureLocation();

            /*
             * World check.
             */
            if (!block.getWorld()
                    .getName()
                    .equalsIgnoreCase(
                            treasure.getWorld()
                    )) {

                continue;
            }

            int treasureX =
                    Location.locToBlock(
                            treasure.getX()
                    );

            int treasureY =
                    Location.locToBlock(
                            treasure.getY()
                    );

            int treasureZ =
                    Location.locToBlock(
                            treasure.getZ()
                    );

            /*
             * The lever must be exactly at the
             * configured treasure coordinates.
             */
            if (block.getX() != treasureX ||
                    block.getY() != treasureY ||
                    block.getZ() != treasureZ) {

                continue;
            }

            /*
             * Correct treasure lever.
             */
            claimTreasure(
                    player,
                    hunt
            );

            return;
        }
    }

    private void claimTreasure(
            Player player,
            Hunt hunt
    ) {

        HuntController controller =
                huntManager.getController(
                        hunt.getId()
                );

        /*
         * Complete the hunt immediately.
         *
         * This prevents another player from
         * claiming the same treasure.
         */
        if (controller != null) {
            controller.complete();
        }

        /*
         * Execute reward commands.
         *
         * Commands are executed as console.
         *
         * {player} is replaced with the
         * winning player's name.
         */
        for (String command :
                hunt.getRewardCommands()) {

            if (command == null ||
                    command.isBlank()) {
                continue;
            }

            String finalCommand =
                    command.replace(
                            "{player}",
                            player.getName()
                    );

            /*
             * Remove a leading slash if the
             * developer accidentally includes one.
             */
            if (finalCommand.startsWith("/")) {
                finalCommand =
                        finalCommand.substring(1);
            }

            plugin.getServer()
                    .dispatchCommand(
                            plugin.getServer()
                                    .getConsoleSender(),
                            finalCommand
                    );
        }

        /*
         * Broadcast the winner.
         *
         * The announcement is bold.
         */
        plugin.getServer()
                .broadcast(
                        Component.text(
                                player.getName() +
                                        " has found " +
                                        hunt.getDisplayName() +
                                        "!"
                        )
                                .color(
                                        NamedTextColor.GOLD
                                )
                                .decorate(
                                        TextDecoration.BOLD
                                )
                );

        /*
         * Play the advancement/achievement-style
         * completion sound to everyone online.
         */
        for (Player onlinePlayer :
                plugin.getServer().getOnlinePlayers()) {

            onlinePlayer.playSound(
                    onlinePlayer.getLocation(),
                    Sound.UI_TOAST_CHALLENGE_COMPLETE,
                    1.0f,
                    1.0f
            );
        }

        /*
         * Private message to the winner.
         *
         * This is also bold.
         */
        player.sendMessage(
                Component.text(
                        "You have found " +
                                hunt.getDisplayName() +
                                "!"
                )
                        .color(
                                NamedTextColor.GREEN
                        )
                        .decorate(
                                TextDecoration.BOLD
                        )
        );

        plugin.getLogger().info(
                player.getName() +
                        " found the treasure for hunt '" +
                        hunt.getId() +
                        "'."
        );
    }
}