package com.scavengerhunt.listener;

import com.scavengerhunt.chatgame.CompassTracker;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class CompassProtectionListener implements Listener {

    /**
     * Prevents the hunt compass from being dropped.
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onDrop(
            PlayerDropItemEvent event
    ) {

        if (CompassTracker.isHuntCompass(
                event.getItemDrop().getItemStack()
        )) {

            event.setCancelled(true);
        }
    }

    /**
     * Prevents the hunt compass from being moved
     * into containers or manipulated through
     * inventory clicks.
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInventoryClick(
            InventoryClickEvent event
    ) {

        if (event.getCurrentItem() != null &&
                CompassTracker.isHuntCompass(
                        event.getCurrentItem()
                )) {

            event.setCancelled(true);
            return;
        }

        if (event.getCursor() != null &&
                CompassTracker.isHuntCompass(
                        event.getCursor()
                )) {

            event.setCancelled(true);
        }
    }

    /**
     * Prevents dragging the hunt compass into
     * another inventory.
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInventoryDrag(
            InventoryDragEvent event
    ) {

        if (CompassTracker.isHuntCompass(
                event.getOldCursor()
        )) {

            event.setCancelled(true);
        }
    }

    /**
     * Prevents the hunt compass from being dropped
     * when the player dies.
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onDeath(
            PlayerDeathEvent event
    ) {

        event.getDrops()
                .removeIf(
                        CompassTracker::isHuntCompass
                );
    }

    /**
     * Stop the grace timer when a player leaves.
     *
     * The compass remains in the player's inventory
     * and will be removed when the player reconnects
     * only if you later choose to persist timers.
     *
     * For now we deliberately do NOT remove the
     * compass here.
     */
    @EventHandler
    public void onQuit(
            PlayerQuitEvent event
    ) {
        // Intentionally empty.
        //
        // Grace-period timers continue while the
        // player is offline.
    }
}