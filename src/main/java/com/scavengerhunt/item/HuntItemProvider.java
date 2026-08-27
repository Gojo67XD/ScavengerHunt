package com.scavengerhunt.item;

import com.scavengerhunt.hunt.Hunt;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public class HuntItemProvider {

    private final JavaPlugin plugin;

    public HuntItemProvider(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Creates the display item for a hunt.
     *
     * Currently supports vanilla items.
     *
     * MMOItems and Nexo will be added through
     * their own isolated integrations later.
     */
    public ItemStack createItem(Hunt hunt) {

        if (hunt == null) {
            return null;
        }

        String type =
                hunt.getItemType();

        if (type == null ||
                type.isBlank()) {

            type = "vanilla";
        }

        switch (type.toLowerCase()) {

            case "vanilla":
                return createVanillaItem(hunt);

            case "mmoitems":
                plugin.getLogger().warning(
                        "MMOItems item requested for hunt '" +
                                hunt.getId() +
                                "', but MMOItems integration is not installed yet."
                );

                return createFallbackItem();

            case "nexo":
                plugin.getLogger().warning(
                        "Nexo item requested for hunt '" +
                                hunt.getId() +
                                "', but Nexo integration is not installed yet."
                );

                return createFallbackItem();

            default:
                plugin.getLogger().warning(
                        "Unknown hunt item type '" +
                                type +
                                "' for hunt '" +
                                hunt.getId() +
                                "'."
                );

                return createFallbackItem();
        }
    }

    /**
     * Creates a normal Bukkit/Paper item.
     */
    private ItemStack createVanillaItem(Hunt hunt) {

        String materialName =
                hunt.getItemMaterial();

        if (materialName == null ||
                materialName.isBlank()) {

            plugin.getLogger().warning(
                    "Hunt '" +
                            hunt.getId() +
                            "' has no vanilla material configured."
            );

            return createFallbackItem();
        }

        Material material =
                Material.matchMaterial(
                        materialName
                );

        if (material == null) {

            plugin.getLogger().warning(
                    "Invalid vanilla material '" +
                            materialName +
                            "' for hunt '" +
                            hunt.getId() +
                            "'."
            );

            return createFallbackItem();
        }

        return new ItemStack(material);
    }

    /**
     * Safe fallback if an item cannot be created.
     */
    private ItemStack createFallbackItem() {

        return new ItemStack(
                Material.BARRIER
        );
    }
}
