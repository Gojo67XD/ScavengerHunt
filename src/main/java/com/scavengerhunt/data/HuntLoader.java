package com.scavengerhunt.data;

import com.scavengerhunt.clue.ClueSet;
import com.scavengerhunt.hunt.Hunt;
import com.scavengerhunt.hunt.HuntManager;
import com.scavengerhunt.hunt.HuntStage;
import com.scavengerhunt.hunt.StageShiftMode;
import com.scavengerhunt.hunt.TreasureLocation;
import com.scavengerhunt.util.TimeParser;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;


import java.io.File;

public class HuntLoader {

    private final JavaPlugin plugin;
    private final HuntManager huntManager;
    private final ClueLoader clueLoader;

    public HuntLoader(JavaPlugin plugin, HuntManager huntManager) {
        this.plugin = plugin;
        this.huntManager = huntManager;
        this.clueLoader = new ClueLoader(plugin);
    }

    public void loadHunts() {

        File itemsFolder =
                new File(plugin.getDataFolder(), "items");

        if (!itemsFolder.exists()) {
            itemsFolder.mkdirs();
        }

        File[] files = itemsFolder.listFiles(
                (directory, name) ->
                        name.toLowerCase().endsWith(".yml")
        );

        if (files == null) {
            return;
        }

        for (File file : files) {
            loadHunt(file);
        }
    }

    private void loadHunt(File file) {

        YamlConfiguration config =
                YamlConfiguration.loadConfiguration(file);

        String id = file.getName()
                .substring(0, file.getName().length() - 4);

        String name = config.getString("name");

        if (name == null || name.isBlank()) {

            plugin.getLogger().warning(
                    "Skipping hunt '" +
                            file.getName() +
                            "' because it has no name."
            );

            return;
        }

        Hunt hunt = new Hunt(id, name);

        String chatLinkingWord =
        config.getString(
                "chat-linking-word",
                name
               );

            hunt.setChatLinkingWord(
              chatLinkingWord
        );

        // -------------------------
        // Treasure
        // -------------------------

        ConfigurationSection treasureSection =
                config.getConfigurationSection("treasure");

        if (treasureSection != null) {

            String world =
                    treasureSection.getString("world");

        if (world != null && !world.isBlank()) {

              double x =
                    treasureSection.getDouble("x");

              double y =
                    treasureSection.getDouble("y");

              double z =
                    treasureSection.getDouble("z");

              hunt.setTreasureLocation(
                      new TreasureLocation(
                          world,
                          x,
                          y,
                          z
                        )
                );

                plugin.getLogger().info(
                     "Loaded treasure location for hunt '" +
                        id +
                        "': " +
                        world +
                        " (" +
                        x +
                        ", " +
                        y +
                        ", " +
                        z +
                        ")"
                );

            } else {

                plugin.getLogger().warning(
                     "Hunt '" +
                        file.getName() +
                        "' has a treasure section but no valid world."
               );
        }

        // -------------------------
        // Rewards
        // -------------------------

        if (config.isList("rewards.commands")) {

               hunt.setRewardCommands(
                  config.getStringList(
                    "rewards.commands"
                )
        );

             plugin.getLogger().info(
              "Loaded " +
                    hunt.getRewardCommands().size() +
                    " reward command(s) for hunt '" +
                    id +
                    "'."
        );
}
}

        // -------------------------
        // Stage progression
        // -------------------------

        if (!loadStageShift(config, hunt, file)) {
            return;
        }

        // -------------------------
        // Stages
        // -------------------------

        loadStages(config, hunt, file);

        if (hunt.getStageCount() == 0) {

            plugin.getLogger().warning(
                    "Skipping hunt '" +
                            file.getName() +
                            "' because it has no valid stages."
            );

            return;
        }

        // -------------------------
        // Clues
        // -------------------------

        ClueSet clueSet =
                clueLoader.loadClues(id);

        hunt.setClueSet(clueSet);

        plugin.getLogger().info(
                "Loaded clue pool for hunt '" +
                        id +
                        "': " +
                        clueSet.getCommon().size() +
                        " common, " +
                        clueSet.getRare().size() +
                        " rare, " +
                        clueSet.getLegendary().size() +
                        " legendary."
        );

        // -------------------------
        // Register hunt
        // -------------------------

        huntManager.registerHunt(hunt);

        plugin.getLogger().info(
                "Loaded hunt: " +
                        name +
                        " (" +
                        id +
                        ")"
        );
    }

    private boolean loadStageShift(
            YamlConfiguration config,
            Hunt hunt,
            File file
    ) {

        String modeValue =
                config.getString(
                        "stage-shift",
                        "manual"
                );

        StageShiftMode mode;

        try {

            mode =
                    StageShiftMode.fromString(modeValue);

        } catch (IllegalArgumentException exception) {

            plugin.getLogger().warning(
                    "Invalid stage-shift mode '" +
                            modeValue +
                            "' in hunt '" +
                            file.getName() +
                            "'. Valid modes are: " +
                            "manual, timer, clues."
            );

            return false;
        }

        hunt.setStageShiftMode(mode);

        // -------------------------
        // TIMER mode
        // -------------------------

        if (mode == StageShiftMode.TIMER) {

            String timer =
                    config.getString(
                            "stage-shift-timer"
                    );

            if (timer == null || timer.isBlank()) {

                plugin.getLogger().warning(
                        "Hunt '" +
                                file.getName() +
                                "' uses stage-shift: timer " +
                                "but has no stage-shift-timer."
                );

                return false;
            }

            try {

                hunt.setStageShiftTimerMillis(
                        TimeParser.parseMillis(timer)
                );

            } catch (IllegalArgumentException exception) {

                plugin.getLogger().warning(
                        "Invalid stage-shift-timer '" +
                                timer +
                                "' in hunt '" +
                                file.getName() +
                                "'."
                );

                return false;
            }
        }

        // -------------------------
        // CLUES mode
        // -------------------------

        if (mode == StageShiftMode.CLUES) {

            if (!config.contains(
                    "stage-shift-clues"
            )) {

                plugin.getLogger().warning(
                        "Hunt '" +
                                file.getName() +
                                "' uses stage-shift: clues " +
                                "but has no stage-shift-clues."
                );

                return false;
            }

            int clueLimit =
                    config.getInt(
                            "stage-shift-clues"
                    );

            if (clueLimit <= 0) {

                plugin.getLogger().warning(
                        "Hunt '" +
                                file.getName() +
                                "' has an invalid " +
                                "stage-shift-clues value: " +
                                clueLimit
                );

                return false;
            }

            hunt.setStageShiftClues(clueLimit);
        }

        return true;
    }

    private void loadStages(
            YamlConfiguration config,
            Hunt hunt,
            File file
    ) {

        ConfigurationSection stagesSection =
                config.getConfigurationSection("stages");

        if (stagesSection == null) {

            plugin.getLogger().warning(
                    "Hunt '" +
                            file.getName() +
                            "' has no stages section."
            );

            return;
        }

        for (String stageId :
                stagesSection.getKeys(false)) {

            ConfigurationSection stageSection =
                    stagesSection
                            .getConfigurationSection(stageId);

            if (stageSection == null) {
                continue;
            }

            HuntStage stage =
                    new HuntStage(stageId);

            // -------------------------
            // Clue timer
            // -------------------------

            String clueTimer =
                    stageSection.getString(
                            "clue-timer"
                    );

            if (clueTimer != null) {

                try {

                    stage.setClueTimerMillis(
                            TimeParser.parseMillis(
                                    clueTimer
                            )
                    );

                } catch (IllegalArgumentException exception) {

                    plugin.getLogger().warning(
                            "Invalid clue-timer '" +
                                    clueTimer +
                                    "' in hunt '" +
                                    file.getName() +
                                    "', stage '" +
                                    stageId +
                                    "'."
                    );
                }
            }

            // -------------------------
            // Rarity weights
            // -------------------------

            ConfigurationSection raritySection =
                    stageSection
                            .getConfigurationSection(
                                    "rarity"
                            );

            if (raritySection != null) {

                stage.setCommonWeight(
                        raritySection.getInt(
                                "common",
                                0
                        )
                );

                stage.setRareWeight(
                        raritySection.getInt(
                                "rare",
                                0
                        )
                );

                stage.setLegendaryWeight(
                        raritySection.getInt(
                                "legendary",
                                0
                        )
                );
            }

            // -------------------------
            // Chat game
            // -------------------------

            ConfigurationSection chatGameSection =
                    stageSection
                            .getConfigurationSection(
                                    "chat-game"
                            );

            if (chatGameSection != null) {

                String interval =
                        chatGameSection.getString(
                                "interval"
                        );

                if (interval != null) {

                    try {

                        stage.setChatGameIntervalMillis(
                                TimeParser.parseMillis(
                                        interval
                                )
                        );

                    } catch (IllegalArgumentException exception) {

                        plugin.getLogger().warning(
                                "Invalid chat-game interval '" +
                                        interval +
                                        "' in hunt '" +
                                        file.getName() +
                                        "', stage '" +
                                        stageId +
                                        "'."
                        );
                    }
                }

                String warnTime =
                      chatGameSection.getString(
                "warn-time"
                );

                if (warnTime != null) {

                try {

                     stage.setChatGameWarnTimeMillis(
                       TimeParser.parseMillis(
                          warnTime
                            )
                        );

        } catch (IllegalArgumentException exception) {

                          plugin.getLogger().warning(
                            "Invalid chat-game warn-time '" +
                              warnTime +
                                 "' in hunt '" +
                                 file.getName() +
                                 "', stage '" +
                                  stageId +
                                     "'."
                         );
               }
        }

                String duration =
                        chatGameSection.getString(
                                "duration"
                        );

                if (duration != null) {

                    try {

                        stage.setChatGameDurationMillis(
                                TimeParser.parseMillis(
                                        duration
                                )
                        );

                    } catch (IllegalArgumentException exception) {

                        plugin.getLogger().warning(
                                "Invalid chat-game duration '" +
                                        duration +
                                        "' in hunt '" +
                                        file.getName() +
                                        "', stage '" +
                                        stageId +
                                        "'."
                        );
                    }
                }

                String gracePeriod =
                        chatGameSection.getString(
                                "grace-period"
                        );

                if (gracePeriod != null) {

                    try {

                        stage.setChatGameGracePeriodMillis(
                                TimeParser.parseMillis(
                                        gracePeriod
                                )
                        );

                    } catch (IllegalArgumentException exception) {

                        plugin.getLogger().warning(
                                "Invalid chat-game grace-period '" +
                                        gracePeriod +
                                        "' in hunt '" +
                                        file.getName() +
                                        "', stage '" +
                                        stageId +
                                        "'."
                        );
                    }
                }

                String selector =
                        chatGameSection.getString(
                                "selector"
                        );

                if (selector != null &&
                        !selector.isBlank()) {

                    stage.setChatGameSelector(
                            selector
                    );
                }
            }

            hunt.addStage(stage);

            plugin.getLogger().info(
                    "Loaded stage '" +
                            stageId +
                            "' for hunt '" +
                            hunt.getId() +
                            "'."
            );
        }
    }
}