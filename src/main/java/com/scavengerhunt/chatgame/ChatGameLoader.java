package com.scavengerhunt.chatgame;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public class ChatGameLoader {

    private final JavaPlugin plugin;

    public ChatGameLoader(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Loads all chat games from a chat-game YAML file.
     */
    public ChatGameSet load(String fileName) {

        ChatGameSet chatGameSet =
                new ChatGameSet();

        File file =
                new File(
                        plugin.getDataFolder(),
                        "chatgames/" + fileName
                );

        if (!file.exists()) {

            plugin.getLogger().warning(
                    "Chat game file '" +
                            fileName +
                            "' does not exist."
            );

            return chatGameSet;
        }

        YamlConfiguration config =
                YamlConfiguration.loadConfiguration(file);

        loadCategory(
                config,
                "trivia",
                chatGameSet
        );

        loadCategory(
                config,
                "fillinblank",
                chatGameSet
        );

        loadCategory(
                config,
                "unscramble",
                chatGameSet
        );

        loadCategory(
                config,
                "typespeed",
                chatGameSet
        );

        loadCategory(
                config,
                "math",
                chatGameSet
        );

        plugin.getLogger().info(
                "Loaded chat games from '" +
                        fileName +
                        "': " +
                        chatGameSet.getTotalCount() +
                        " total."
        );

        return chatGameSet;
    }

    /**
     * Loads one category from the YAML file.
     */
    private void loadCategory(
            YamlConfiguration config,
            String category,
            ChatGameSet chatGameSet
    ) {

        ConfigurationSection section =
                config.getConfigurationSection(
                        category
                );

        if (section == null) {

            plugin.getLogger().warning(
                    "Chat game file is missing " +
                            "category '" +
                            category +
                            "'."
            );

            return;
        }

        for (String key :
                section.getKeys(false)) {

            ConfigurationSection gameSection =
                    section.getConfigurationSection(key);

            if (gameSection == null) {
                continue;
            }

            String question =
                    gameSection.getString(
                            "question"
                    );

            String answer =
                    gameSection.getString(
                            "answer"
                    );

            if (question == null ||
                    question.isBlank()) {

                plugin.getLogger().warning(
                        "Skipping chat game in category '" +
                                category +
                                "' because it has no question."
                );

                continue;
            }

            if (answer == null ||
                    answer.isBlank()) {

                plugin.getLogger().warning(
                        "Skipping chat game in category '" +
                                category +
                                "' because it has no answer."
                );

                continue;
            }

            /*
             * The category becomes the ChatGame type.
             *
             * Examples:
             * trivia
             * fillinblank
             * unscramble
             * typespeed
             * math
             */
            ChatGame game =
                    new ChatGame(
                            category.toLowerCase(),
                            question,
                            answer
                    );

            addToCategory(
                    category,
                    chatGameSet,
                    game
            );
        }
    }

    /**
     * Adds a loaded game to its correct category.
     */
    private void addToCategory(
            String category,
            ChatGameSet chatGameSet,
            ChatGame game
    ) {

        switch (category.toLowerCase()) {

            case "trivia" ->
                    chatGameSet.addTrivia(game);

            case "fillinblank" ->
                    chatGameSet.addFillInBlank(game);

            case "unscramble" ->
                    chatGameSet.addUnscramble(game);

            case "typespeed" ->
                    chatGameSet.addTypeSpeed(game);

            case "math" ->
                    chatGameSet.addMath(game);

            default ->
                    plugin.getLogger().warning(
                            "Unknown chat game category '" +
                                    category +
                                    "'."
                    );
        }
    }
}