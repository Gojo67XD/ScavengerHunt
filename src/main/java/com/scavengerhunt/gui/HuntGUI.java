package com.scavengerhunt.gui;

import com.scavengerhunt.hunt.Hunt;
import com.scavengerhunt.hunt.HuntManager;
import com.scavengerhunt.hunt.HuntStage;
import com.scavengerhunt.hunt.HuntState;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class HuntGUI implements Listener {

    private static final String TITLE = "Active Hunts";
    private static final int SIZE = 27;

    private final JavaPlugin plugin;
    private final HuntManager huntManager;

    /*
     * Each player gets their own refresh task.
     *
     * This is important because the GUI is player-specific.
     */
    private final Map<UUID, ScheduledTask> refreshTasks;

    public HuntGUI(
            JavaPlugin plugin,
            HuntManager huntManager
    ) {

        this.plugin = plugin;
        this.huntManager = huntManager;

        this.refreshTasks =
                new HashMap<>();

        plugin.getServer()
                .getPluginManager()
                .registerEvents(
                        this,
                        plugin
                );
    }

    // =========================================================
    // OPEN
    // =========================================================

    /**
     * Opens the Active Hunts GUI.
     */
    public void open(Player player) {

        if (player == null) {
            return;
        }

        /*
         * Stop any previous refresh task belonging
         * to this player.
         */
        stopRefreshTask(player);

        Inventory inventory =
                Bukkit.createInventory(
                        null,
                        SIZE,
                        Component.text(
                                TITLE
                        )
                                .color(
                                        NamedTextColor.DARK_PURPLE
                                )
                                .decorate(
                                        TextDecoration.BOLD
                                )
                );

        player.openInventory(inventory);

        refresh(player);

        startRefreshTask(player);
    }

    // =========================================================
    // REFRESH
    // =========================================================

    /**
     * Refreshes the GUI.
     *
     * The border, header and close button are
     * recreated every refresh so they are never
     * accidentally removed.
     */
    private void refresh(Player player) {

        if (player == null) {
            return;
        }

        if (!isViewingHuntGUI(player)) {
            return;
        }

        Inventory inventory =
                player.getOpenInventory()
                        .getTopInventory();

        /*
         * Clear everything before rebuilding
         * the GUI.
         */
        inventory.clear();

        /*
         * -----------------------------------------------------
         * BORDER
         * -----------------------------------------------------
         *
         * Black stained glass surrounds the GUI.
         */
        ItemStack border =
                createBorderItem();

        int[] borderSlots = {

                // Top row
                0, 1, 2, 3, 4, 5, 6, 7, 8,

                // Bottom row
                18, 19, 20, 21, 22, 23, 24, 25, 26,

                // Left / right sides
                9, 17
        };

        for (int slot : borderSlots) {

            inventory.setItem(
                    slot,
                    border
            );
        }

        /*
         * -----------------------------------------------------
         * HEADER
         * -----------------------------------------------------
         *
         * Nether Star in slot 4.
         */
        inventory.setItem(
                4,
                createHeaderItem()
        );

        /*
         * -----------------------------------------------------
         * CLOSE BUTTON
         * -----------------------------------------------------
         *
         * Bottom-right corner.
         */
        inventory.setItem(
                22,
                createCloseItem()
        );

        /*
         * -----------------------------------------------------
         * ACTIVE HUNTS
         * -----------------------------------------------------
         *
         * Hunts occupy:
         *
         * 10 11 12 13 14 15 16
         */
        int slot = 10;

        for (Hunt hunt :
                huntManager.getHunts()) {

            /*
             * Only ACTIVE hunts are displayed.
             */
            if (hunt.getState() !=
                    HuntState.ACTIVE) {

                continue;
            }

            /*
             * Prevent overflow.
             */
            if (slot > 16) {
                break;
            }

            inventory.setItem(
                    slot,
                    createHuntItem(hunt)
            );

            slot++;
        }
    }

    // =========================================================
    // BORDER ITEM
    // =========================================================

    private ItemStack createBorderItem() {

        ItemStack item =
                new ItemStack(
                        Material.BLACK_STAINED_GLASS_PANE
                );

        ItemMeta meta =
                item.getItemMeta();

        if (meta == null) {
            return item;
        }

        meta.displayName(
                Component.text(" ")
        );

        item.setItemMeta(meta);

        return item;
    }

    // =========================================================
    // HEADER ITEM
    // =========================================================

    private ItemStack createHeaderItem() {

        ItemStack item =
                new ItemStack(
                        Material.NETHER_STAR
                );

        ItemMeta meta =
                item.getItemMeta();

        if (meta == null) {
            return item;
        }

        meta.displayName(
                Component.text(
                        "Active Hunts"
                )
                        .color(
                                NamedTextColor.GOLD
                        )
                        .decorate(
                                TextDecoration.BOLD
                        )
        );

        List<Component> lore =
                new ArrayList<>();

        lore.add(
                Component.text(
                        "Currently active scavenger hunts."
                )
                        .color(
                                NamedTextColor.GRAY
                        )
        );

        meta.lore(lore);

        meta.addItemFlags(
                ItemFlag.HIDE_ATTRIBUTES,
                ItemFlag.HIDE_ENCHANTS,
                ItemFlag.HIDE_UNBREAKABLE
        );

        item.setItemMeta(meta);

        return item;
    }

    // =========================================================
    // CLOSE BUTTON
    // =========================================================

    private ItemStack createCloseItem() {

        ItemStack item =
                new ItemStack(
                        Material.BARRIER
                );

        ItemMeta meta =
                item.getItemMeta();

        if (meta == null) {
            return item;
        }

        meta.displayName(
                Component.text(
                        "Close"
                )
                        .color(
                                NamedTextColor.RED
                        )
                        .decorate(
                                TextDecoration.BOLD
                        )
        );

        meta.lore(
                List.of(
                        Component.text(
                                "Click to close."
                        )
                                .color(
                                        NamedTextColor.GRAY
                                )
                )
        );

        meta.addItemFlags(
                ItemFlag.HIDE_ATTRIBUTES,
                ItemFlag.HIDE_ENCHANTS,
                ItemFlag.HIDE_UNBREAKABLE
        );

        item.setItemMeta(meta);

        return item;
    }

    // =========================================================
    // HUNT ITEM
    // =========================================================

    /**
     * Creates the item representing an active hunt.
     */
    private ItemStack createHuntItem(
            Hunt hunt
    ) {

        Material material;

        try {

            material =
                    Material.valueOf(
                            hunt.getItemMaterial()
                                    .toUpperCase()
                    );

        } catch (IllegalArgumentException exception) {

            material =
                    Material.NETHER_STAR;
        }

        ItemStack item =
                new ItemStack(material);

        ItemMeta meta =
                item.getItemMeta();

        if (meta == null) {
            return item;
        }

        /*
         * Hunt name.
         */
        meta.displayName(
                Component.text(
                        hunt.getDisplayName()
                )
                        .color(
                                NamedTextColor.GOLD
                        )
                        .decorate(
                                TextDecoration.BOLD
                        )
        );

        List<Component> lore =
                new ArrayList<>();

        /*
         * Active status.
         */
        lore.add(
                Component.text(
                        "Active Hunt"
                )
                        .color(
                                NamedTextColor.GREEN
                        )
        );

        /*
         * Current stage.
         */
        HuntStage stage =
                hunt.getCurrentStage();

        if (stage != null) {

            lore.add(
                    Component.text(
                            "Current Stage: "
                    )
                            .color(
                                    NamedTextColor.GRAY
                            )
                            .append(
                                    Component.text(
                                            stage.getDisplayName()
                                    )
                                            .color(
                                                    NamedTextColor.WHITE
                                            )
                            )
            );
        }

        meta.lore(lore);

        meta.addItemFlags(
                ItemFlag.HIDE_ATTRIBUTES,
                ItemFlag.HIDE_ENCHANTS,
                ItemFlag.HIDE_UNBREAKABLE
        );

        item.setItemMeta(meta);

        return item;
    }

    // =========================================================
    // REFRESH TASK
    // =========================================================

    /**
     * Starts the periodic GUI refresh for this player.
     *
     * Uses the player's EntityScheduler because
     * Canvas uses region-threaded scheduling.
     */
    private void startRefreshTask(
            Player player
    ) {

        if (player == null) {
            return;
        }

        stopRefreshTask(player);

        ScheduledTask refreshTask =
                player.getScheduler()
                        .runAtFixedRate(
                                plugin,

                                scheduledTask -> {
                                    /*
                                     * Player scheduler automatically
                                     * handles the player becoming
                                     * invalid / removed.
                                     */
                                },

                                () -> {

                                    /*
                                     * Stop refreshing once
                                     * the GUI is closed.
                                     */
                                    if (!isViewingHuntGUI(player)) {

                                        stopRefreshTask(player);

                                        return;
                                    }

                                    refresh(player);
                                },

                                10L,
                                10L
                        );

        if (refreshTask != null) {

            refreshTasks.put(
                    player.getUniqueId(),
                    refreshTask
            );
        }
    }

    /**
     * Stops the refresh task belonging
     * to this player.
     */
    private void stopRefreshTask(
            Player player
    ) {

        if (player == null) {
            return;
        }

        UUID uuid =
                player.getUniqueId();

        ScheduledTask task =
                refreshTasks.remove(uuid);

        if (task != null) {
            task.cancel();
        }
    }

    // =========================================================
    // GUI CHECK
    // =========================================================

    /**
     * Checks whether the player is currently
     * viewing the Hunt GUI.
     */
    private boolean isViewingHuntGUI(
            Player player
    ) {

        if (player == null) {
            return false;
        }

        return player.getOpenInventory()
                .title()
                .equals(
                        Component.text(
                                TITLE
                        )
                                .color(
                                        NamedTextColor.DARK_PURPLE
                                )
                                .decorate(
                                        TextDecoration.BOLD
                                )
                );
    }

    // =========================================================
    // INVENTORY CLICK
    // =========================================================

    /**
     * Protects the GUI from item movement.
     *
     * The close button is handled here.
     */
    @EventHandler
    public void onInventoryClick(
            InventoryClickEvent event
    ) {

        if (!(event.getWhoClicked()
                instanceof Player player)) {

            return;
        }

        if (!isViewingHuntGUI(player)) {
            return;
        }

        /*
         * Always prevent taking/moving items.
         */
        event.setCancelled(true);

        /*
         * Only respond to clicks in the
         * top inventory.
         */
        if (event.getClickedInventory() == null ||
                event.getClickedInventory()
                        != player.getOpenInventory()
                                .getTopInventory()) {

            return;
        }

        /*
         * Bottom-right close button.
         */
        if (event.getSlot() == 22) {

            player.playSound(
                    player.getLocation(),
                    org.bukkit.Sound.BLOCK_CHEST_CLOSE,
                    1.0f,
                    1.0f
            );

            player.closeInventory();

            stopRefreshTask(player);
        }
    }

    // =========================================================
    // INVENTORY DRAG
    // =========================================================

    /**
     * Prevents players from dragging items
     * inside the GUI.
     */
    @EventHandler
    public void onInventoryDrag(
            InventoryDragEvent event
    ) {

        if (!(event.getWhoClicked()
                instanceof Player player)) {

            return;
        }

        if (!isViewingHuntGUI(player)) {
            return;
        }

        event.setCancelled(true);
    }

    // =========================================================
    // SHUTDOWN
    // =========================================================

    /**
     * Stops all GUI refresh tasks.
     */
    public void shutdown() {

        for (ScheduledTask task :
                refreshTasks.values()) {

            if (task != null) {
                task.cancel();
            }
        }

        refreshTasks.clear();
    }
}
