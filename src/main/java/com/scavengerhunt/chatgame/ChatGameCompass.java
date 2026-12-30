package com.scavengerhunt.chatgame;

import com.scavengerhunt.hunt.Hunt;
import com.scavengerhunt.hunt.TreasureLocation;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.CompassMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ChatGameCompass {

    private final JavaPlugin plugin;

    private final NamespacedKey compassKey;

    /*
     * Tracks the expiration task for every player
     * currently holding a hunt compass.
     */
    private final Map<UUID, ScheduledTask> expirationTasks;

    /*
     * Tracks the compass update task for every player.
     */
    private final Map<UUID, ScheduledTask> updateTasks;

    public ChatGameCompass(
            JavaPlugin plugin
    ) {

        this.plugin = plugin;

        this.compassKey =
                new NamespacedKey(
                        plugin,
                        "chat_game_compass"
                );

        this.expirationTasks =
                new HashMap<>();

        this.updateTasks =
                new HashMap<>();
    }

    /**
     * Gives a temporary hunt compass to a player.
     */
    public void giveCompass(
            Player player,
            Hunt hunt,
            long gracePeriodMillis
    ) {

        if (player == null ||
                hunt == null) {

            return;
        }

        TreasureLocation treasure =
                hunt.getTreasureLocation();

        if (treasure == null) {

            plugin.getLogger().warning(
                    "Cannot give hunt compass to '" +
                            player.getName() +
                            "' because hunt '" +
                            hunt.getId() +
                            "' has no treasure location."
            );

            return;
        }

        /*
         * Remove any previous chat-game compass
         * belonging to this system.
         */
        removeCompass(player);

        ItemStack compass =
                new ItemStack(
                        Material.COMPASS
                );

        CompassMeta meta =
                (CompassMeta) compass.getItemMeta();

        if (meta != null) {

            meta.setDisplayName(
                    ChatColor.GOLD +
                            "Hunt Compass"
            );

            meta.setLore(
                    java.util.List.of(
                            ChatColor.GRAY +
                                    "Points toward the treasure."
                    )
            );

            meta.getPersistentDataContainer()
                    .set(
                            compassKey,
                            PersistentDataType.BYTE,
                            (byte) 1
                    );

            meta.addItemFlags(
                    ItemFlag.HIDE_ATTRIBUTES
            );

            compass.setItemMeta(meta);
        }

        /*
         * Give the compass to the player.
         */
        player.getInventory().addItem(compass);

        /*
         * Immediately point toward the treasure.
         */
        updateCompass(
                player,
                hunt
        );

        /*
         * Canvas/Folia-safe player scheduler.
         *
         * The task is attached to the player entity,
         * rather than using Bukkit's global scheduler.
         *
         * Updates every 10 ticks (0.5 seconds).
         */
        ScheduledTask updateTask =
                player.getScheduler()
                        .runAtFixedRate(
                                plugin,

                                scheduledTask -> {

                                    if (!player.isOnline()) {
                                        return;
                                    }

                                    updateCompass(
                                            player,
                                            hunt
                                    );
                                },

                                /*
                                 * Called if the entity scheduler
                                 * can no longer run the task.
                                 */
                                () -> {
                                },

                                1L,
                                10L
                        );

        if (updateTask != null) {

            updateTasks.put(
                    player.getUniqueId(),
                    updateTask
            );
        }

        /*
         * Grace period <= 0 means the compass is
         * removed immediately.
         */
        if (gracePeriodMillis <= 0) {

            removeCompass(player);
            return;
        }

        long graceTicks =
                Math.max(
                        1,
                        (gracePeriodMillis + 49) / 50
                );

        /*
         * Canvas/Folia-safe delayed player task.
         */
        ScheduledTask expirationTask =
                player.getScheduler()
                        .runDelayed(
                                plugin,

                                scheduledTask ->
                                        removeCompass(player),

                                /*
                                 * Called if the player entity
                                 * is retired before the task runs.
                                 */
                                () -> {
                                },

                                graceTicks
                        );

        if (expirationTask != null) {

            expirationTasks.put(
                    player.getUniqueId(),
                    expirationTask
            );
        }
    }

    /**
     * Updates the player's compass target.
     */
    private void updateCompass(
            Player player,
            Hunt hunt
    ) {

        if (player == null ||
                hunt == null) {

            return;
        }

        TreasureLocation treasure =
                hunt.getTreasureLocation();

        if (treasure == null) {
            return;
        }

        World world =
                Bukkit.getWorld(
                        treasure.getWorld()
                );

        if (world == null) {
            return;
        }

        /*
         * A normal compass can only point to a target
         * in the player's current world.
         */
        if (!player.getWorld()
                .getUID()
                .equals(world.getUID())) {

            return;
        }

        Location target =
                new Location(
                        world,
                        treasure.getX(),
                        treasure.getY(),
                        treasure.getZ()
                );

        player.setCompassTarget(target);
    }

    /**
     * Removes the temporary hunt compass from
     * the player's inventory.
     */
    public void removeCompass(
            Player player
    ) {

        if (player == null) {
            return;
        }

        UUID uuid =
                player.getUniqueId();

        ScheduledTask expirationTask =
                expirationTasks.remove(uuid);

        if (expirationTask != null) {
            expirationTask.cancel();
        }

        ScheduledTask updateTask =
                updateTasks.remove(uuid);

        if (updateTask != null) {
            updateTask.cancel();
        }

        /*
         * Remove only the compass created by this
         * system.
         */
        for (int slot = 0;
             slot < player.getInventory().getSize();
             slot++) {

            ItemStack item =
                    player.getInventory()
                            .getItem(slot);

            if (!isHuntCompass(item)) {
                continue;
            }

            player.getInventory()
                    .setItem(
                            slot,
                            null
                    );
        }
    }

    /**
     * Checks whether an item is one of our
     * temporary hunt compasses.
     */
    private boolean isHuntCompass(
            ItemStack item
    ) {

        if (item == null ||
                item.getType() != Material.COMPASS) {

            return false;
        }

        if (!(item.getItemMeta()
                instanceof CompassMeta meta)) {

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
     * Removes all tracked compass tasks.
     */
    public void shutdown() {

        for (ScheduledTask task :
                expirationTasks.values()) {

            task.cancel();
        }

        for (ScheduledTask task :
                updateTasks.values()) {

            task.cancel();
        }

        expirationTasks.clear();
        updateTasks.clear();
    }
}

