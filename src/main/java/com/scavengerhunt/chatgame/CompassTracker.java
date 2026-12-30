package com.scavengerhunt.chatgame;

import com.scavengerhunt.hunt.Hunt;
import com.scavengerhunt.hunt.TreasureLocation;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;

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

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class CompassTracker {

    private static final Map<UUID, ScheduledTask> activeTrackers =
            new HashMap<>();

    private static NamespacedKey compassKey;

    private CompassTracker() {
    }

    // =========================================================
    // INITIALIZATION
    // =========================================================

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

    // =========================================================
    // GIVE COMPASS
    // =========================================================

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

        meta.displayName(
                Component.text(
                        "Hunt Compass"
                )
                        .color(
                                NamedTextColor.LIGHT_PURPLE
                        )
                        .decorate(
                                TextDecoration.BOLD
                        )
        );

        /*
         * Mark this as one of our hunt compasses.
         */
        meta.getPersistentDataContainer()
                .set(
                        compassKey,
                        PersistentDataType.BYTE,
                        (byte) 1
                );

        /*
         * Store the treasure location directly
         * inside the compass.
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

        /*
         * Make sure there is somewhere to put
         * the compass.
         */
        if (inventory.firstEmpty() == -1) {

            player.sendMessage(
                    Component.text(
                            "Your inventory is full. "
                                    + "The Hunt Compass could not be given."
                    )
                            .color(
                                    NamedTextColor.RED
                            )
            );

            return;
        }

        inventory.addItem(compass);
    }

    // =========================================================
    // START TRACKING
    // =========================================================

    /**
     * Starts the grace-period timer.
     *
     * Uses Canvas/Folia's global region scheduler.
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

        /*
         * Prevent multiple timers for the same player.
         */
        stopTracking(player);

        /*
         * If there is no grace period, remove the
         * compass immediately.
         */
        if (durationMillis <= 0) {

            removeCompass(player);

            if (player.isOnline()) {
                sendGraceEndedMessage(player);
            }

            return;
        }

        /*
         * Schedule the compass removal using the
         * global region scheduler.
         */
        ScheduledTask removalTask =
                plugin.getServer()
                        .getGlobalRegionScheduler()
                        .runDelayed(
                                plugin,
                                scheduledTask -> {

                                    /*
                                     * The scheduled task has executed.
                                     * Remove its reference first.
                                     */
                                    activeTrackers.remove(
                                            player.getUniqueId()
                                    );

                                    /*
                                     * Remove every hunt compass.
                                     */
                                    removeCompass(player);

                                    /*
                                     * Notify the player if they
                                     * are still online.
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

        if (removalTask != null) {

            activeTrackers.put(
                    player.getUniqueId(),
                    removalTask
            );
        }
    }

    // =========================================================
    // STOP TRACKING
    // =========================================================

    /**
     * Stops the active grace-period timer.
     */
    public static void stopTracking(
            Player player
    ) {

        if (player == null) {
            return;
        }

        ScheduledTask task =
                activeTrackers.remove(
                        player.getUniqueId()
                );

        if (task != null) {
            task.cancel();
        }
    }

    // =========================================================
    // REMOVE COMPASS
    // =========================================================

    /**
     * Removes every hunt compass from the
     * player's inventory.
     *
     * Checks:
     * - Main inventory
     * - Hotbar
     * - Off-hand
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

    // =========================================================
    // CHECK COMPASS
    // =========================================================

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

    // =========================================================
    // GRACE PERIOD MESSAGE
    // =========================================================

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
                        .color(
                                NamedTextColor.RED
                        )
                        .decorate(
                                TextDecoration.BOLD
                        )
        );

        player.playSound(
                player.getLocation(),
                Sound.BLOCK_BEACON_DEACTIVATE,
                1.0f,
                1.0f
        );
    }

    // =========================================================
    // TREASURE LOCATION
    // =========================================================

    /**
     * Gets the treasure location from the hunt.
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

    // =========================================================
    // INITIALIZATION CHECK
    // =========================================================

    private static void ensureInitialized(
            JavaPlugin plugin
    ) {

        if (compassKey == null) {
            initialize(plugin);
        }
    }

    // =========================================================
    // TIME CONVERSION
    // =========================================================

    /**
     * Converts milliseconds to Minecraft ticks.
     *
     * Rounds upward so a configured duration
     * is never shortened.
     */
    private static long millisToTicks(
            long millis
    ) {

        return Math.max(
                1,
                (millis + 49) / 50
        );
    }
}