package com.scavengerhunt.data;

import com.scavengerhunt.clue.Clue;
import com.scavengerhunt.clue.ClueSet;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public class ClueLoader {

    private final JavaPlugin plugin;

    public ClueLoader(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public ClueSet loadClues(String huntId) {

        File file = new File(
                new File(plugin.getDataFolder(), "messages"),
                huntId + "messages.yml"
        );

        if (!file.exists()) {

            plugin.getLogger().warning(
                    "No messages file found for hunt '" +
                            huntId +
                            "'."
            );

            return new ClueSet();
        }

        YamlConfiguration config =
                YamlConfiguration.loadConfiguration(file);

        ClueSet clueSet = new ClueSet();

        String linkingWord =
                config.getString("linking-word", "");
                
        clueSet.setLinkingWord(linkingWord);

        ConfigurationSection cluesSection =
                config.getConfigurationSection("clues");

        if (cluesSection == null) {

            plugin.getLogger().warning(
                    "Messages file '" +
                            file.getName() +
                            "' has no clues section."
            );

            return clueSet;
        }

        loadRarity(
                cluesSection,
                "common",
                clueSet
        );

        loadRarity(
                cluesSection,
                "rare",
                clueSet
        );

        loadRarity(
                cluesSection,
                "legendary",
                clueSet
        );

        plugin.getLogger().info(
                "Loaded clues for hunt '" +
                        huntId +
                        "'."
        );

        return clueSet;
    }

    private void loadRarity(
            ConfigurationSection cluesSection,
            String rarity,
            ClueSet clueSet
    ) {

        if (!cluesSection.isList(rarity)) {
            return;
        }

        for (String text :
                cluesSection.getStringList(rarity)) {

            if (text == null || text.isBlank()) {
                continue;
            }

            clueSet.addClue(
                    new Clue(rarity, text)
            );
        }
    }
}