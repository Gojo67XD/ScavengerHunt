package com.scavengerhunt.chatgame;

import com.scavengerhunt.hunt.Hunt;
import com.scavengerhunt.hunt.TreasureLocation;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.CompassMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class CompassTracker {

    private static final Map<UUID, BukkitTask> activeTrackers =
            new HashMap<>();

    private static NamespacedKey compassKey;

    private CompassTracker() {
    }

    /**
     * Initializes the persistent-data key.
     */
    public static void initialize(
            JavaPlugin plugin
    ) {

        if (plugin == null) {
            return;
        }

        compassKey =
                new NamespacedKey(
                        plugin,
                        "hunt_tracking_compass"
                );
    }

    /**
     * Gives the player a hunt-specific
     * tracking compass.
     */
    public static void giveCompass(
            JavaPlugin plugin,
            Player player,
            Hunt hunt
    ) {

        if (plugin == null ||
                player == null ||
                hunt == null ||
                !hunt.hasTreasureLocation()) {

            return;
        }

        ensureInitialized(plugin);

        Location target =
                getTreasureLocation(hunt);

        if (target == null) {
            return;
        }

        ItemStack compass =
                new ItemStack(
                        Material.COMPASS
                );

        CompassMeta meta =
                (CompassMeta) compass.getItemMeta();

        if (meta == null) {
            return;
        }

        meta.setDisplayName(
                "§d§lHunt Compass"
        );

        meta.getPersistentDataContainer()
                .set(
                        compassKey,
                        PersistentDataType.BYTE,
                        (byte) 1
                );

        /*
         * Store the treasure location directly
         * inside this compass.
         */
        meta.setLodestone(target);

        /*
         * The location does not need an actual
         * lodestone block.
         */
        meta.setLodestoneTracked(false);

        compass.setItemMeta(meta);

        PlayerInventory inventory =
        player.getInventory();

        if (inventory.firstEmpty() == -1) {

          player.sendMessage(
                 Component.text(
                       "Your inventory is full. "
                            + "The Hunt Compass could not be given."
                )
                    .color(NamedTextColor.RED)
        );

         return;
   }

inventory.addItem(compass);
    }

    /**
     * Starts the grace-period timer.
     */
    public static void startTracking(
            JavaPlugin plugin,
            Player player,
            Hunt hunt,
            long durationMillis
    ) {

        if (plugin == null ||
                player == null ||
                hunt == null ||
                !hunt.hasTreasureLocation()) {

            return;
        }

        ensureInitialized(plugin);

        stopTracking(player);

        if (durationMillis <= 0) {

            removeCompass(player);

            sendGraceEndedMessage(player);

            return;
        }

        BukkitTask removalTask =
                Bukkit.getScheduler()
                        .runTaskLater(
                                plugin,
                                () -> {

                                    /*
                                     * Stop the grace timer first.
                                     */
                                    stopTracking(player);

                                    /*
                                     * Remove every compass belonging
                                     * to the scavenger hunt.
                                     */
                                    removeCompass(player);

                                    /*
                                     * Tell the player.
                                     */
                                    if (player.isOnline()) {

                                        sendGraceEndedMessage(
                                                player
                                        );
                                    }

                                },
                                millisToTicks(
                                        durationMillis
                                )
                        );

        activeTrackers.put(
                player.getUniqueId(),
                removalTask
        );
    }

    /**
     * Stops the active grace-period timer.
     */
    public static void stopTracking(
            Player player
    ) {

        if (player == null) {
            return;
        }

        BukkitTask task =
                activeTrackers.remove(
                        player.getUniqueId()
                );

        if (task != null) {
            task.cancel();
        }
    }

    /**
     * Removes every hunt compass from the
     * player's inventory.
     *
     * This checks both normal inventory and
     * off-hand.
     */
    public static void removeCompass(
            Player player
    ) {

        if (player == null) {
            return;
        }

        PlayerInventory inventory =
                player.getInventory();

        /*
         * Main inventory + hotbar.
         */
        for (int slot = 0;
             slot < inventory.getSize();
             slot++) {

            ItemStack item =
                    inventory.getItem(slot);

            if (isHuntCompass(item)) {

                inventory.setItem(
                        slot,
                        null
                );
            }
        }

        /*
         * Off-hand.
         */
        ItemStack offHand =
                inventory.getItemInOffHand();

        if (isHuntCompass(offHand)) {

            inventory.setItemInOffHand(
                    null
            );
        }
    }

    /**
     * Checks whether an item is one of
     * our hunt compasses.
     */
    public static boolean isHuntCompass(
            ItemStack item
    ) {

        if (item == null ||
                item.getType() != Material.COMPASS ||
                compassKey == null) {

            return false;
        }

        ItemMeta meta =
                item.getItemMeta();

        if (meta == null) {
            return false;
        }

        Byte value =
                meta.getPersistentDataContainer()
                        .get(
                                compassKey,
                                PersistentDataType.BYTE
                        );

        return value != null &&
                value == (byte) 1;
    }

    /**
     * Sends the grace-period ending message.
     */
    private static void sendGraceEndedMessage(
            Player player
    ) {

        player.sendMessage(
                Component.text(
                        "Your Grace Period Has Ended"
                )
                        .color(NamedTextColor.RED)
                        .decorate(TextDecoration.BOLD)
        );

        player.playSound(
                player.getLocation(),
                Sound.BLOCK_BEACON_DEACTIVATE,
                1.0f,
                1.0f
        );
    }

    /**
     * Gets the treasure location.
     */
    private static Location getTreasureLocation(
            Hunt hunt
    ) {

        TreasureLocation treasure =
                hunt.getTreasureLocation();

        if (treasure == null) {
            return null;
        }

        org.bukkit.World world =
                Bukkit.getWorld(
                        treasure.getWorld()
                );

        if (world == null) {
            return null;
        }

        return new Location(
                world,
                treasure.getX(),
                treasure.getY(),
                treasure.getZ()
        );
    }

    private static void ensureInitialized(
            JavaPlugin plugin
    ) {

        if (compassKey == null) {
            initialize(plugin);
        }
    }

    private static long millisToTicks(
            long millis
    ) {

        return Math.max(
                1,
                (millis + 49) / 50
        );
    }
}