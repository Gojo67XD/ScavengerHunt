package com.scavengerhunt.data;

import com.scavengerhunt.clue.ClueSet;
import com.scavengerhunt.hunt.Hunt;
import com.scavengerhunt.hunt.HuntController;
import com.scavengerhunt.hunt.HuntManager;
import com.scavengerhunt.hunt.HuntStage;
import com.scavengerhunt.hunt.HuntState;
import com.scavengerhunt.hunt.StageShiftMode;
import com.scavengerhunt.hunt.TreasureLocation;
import com.scavengerhunt.util.TimeParser;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.HashSet;
import java.util.Set;

public class HuntLoader {

    private final JavaPlugin plugin;
    private final HuntManager huntManager;
    private final ClueLoader clueLoader;

    public HuntLoader(
            JavaPlugin plugin,
            HuntManager huntManager
    ) {
        this.plugin = plugin;
        this.huntManager = huntManager;
        this.clueLoader = new ClueLoader(plugin);
    }

    // =========================================================
    // LOAD ALL HUNTS
    // =========================================================

    public void loadHunts() {

        File itemsFolder =
                new File(
                        plugin.getDataFolder(),
                        "items"
                );

        if (!itemsFolder.exists()) {
            itemsFolder.mkdirs();
        }

        File[] files =
                itemsFolder.listFiles(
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

    // =========================================================
    // LOAD ONE HUNT
    // =========================================================

    private void loadHunt(File file) {

        YamlConfiguration config =
                YamlConfiguration.loadConfiguration(file);

        String id =
                file.getName()
                        .substring(
                                0,
                                file.getName().length() - 4
                        );

        String name =
                config.getString("name");

        if (name == null || name.isBlank()) {

            plugin.getLogger().warning(
                    "Skipping hunt '" +
                            file.getName() +
                            "' because it has no name."
            );

            return;
        }

        Hunt hunt =
                new Hunt(
                        id,
                        name
                );

        // =====================================================
        // DISPLAY ITEM
        // =====================================================

        ConfigurationSection itemSection =
                config.getConfigurationSection("item");

        if (itemSection != null) {

            String itemType =
                    itemSection.getString(
                            "type",
                            "vanilla"
                    );

            hunt.setItemType(itemType);

            String material =
                    itemSection.getString(
                            "material"
                    );

            if (material != null &&
                    !material.isBlank()) {

                hunt.setItemMaterial(material);
            }

            String itemId =
                    itemSection.getString(
                            "id"
                    );

            if (itemId != null &&
                    !itemId.isBlank()) {

                hunt.setItemId(itemId);
            }

            String category =
                    itemSection.getString(
                            "category"
                    );

            if (category != null &&
                    !category.isBlank()) {

                hunt.setItemCategory(category);
            }
        }

        // =====================================================
        // CHAT LINKING WORD
        // =====================================================

        String chatLinkingWord =
                config.getString(
                        "chat-linking-word",
                        name
                );

        hunt.setChatLinkingWord(
                chatLinkingWord
        );

        // =====================================================
        // TREASURE
        // =====================================================

        ConfigurationSection treasureSection =
                config.getConfigurationSection(
                        "treasure"
                );

        if (treasureSection != null) {

            String world =
                    treasureSection.getString(
                            "world"
                    );

            if (world != null &&
                    !world.isBlank()) {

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
        }

        // =====================================================
        // REWARDS
        // =====================================================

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

        // =====================================================
        // STAGE PROGRESSION
        // =====================================================

        if (!loadStageShift(
                config,
                hunt,
                file
        )) {
            return;
        }

        // =====================================================
        // STAGES
        // =====================================================

        loadStages(
                config,
                hunt,
                file
        );

        if (hunt.getStageCount() == 0) {

            plugin.getLogger().warning(
                    "Skipping hunt '" +
                            file.getName() +
                            "' because it has no valid stages."
            );

            return;
        }

        // =====================================================
        // CLUES
        // =====================================================

        ClueSet clueSet =
                clueLoader.loadClues(id);

        hunt.setClueSet(
                clueSet
        );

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

        // =====================================================
        // REGISTER
        // =====================================================

        huntManager.registerHunt(
                hunt
        );

        plugin.getLogger().info(
                "Loaded hunt: " +
                        name +
                        " (" +
                        id +
                        ")"
        );
    }

    // =========================================================
    // STAGE SHIFT CONFIGURATION
    // =========================================================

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
                    StageShiftMode.fromString(
                            modeValue
                    );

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

        hunt.setStageShiftMode(
                mode
        );

        // =====================================================
        // TIMER MODE
        // =====================================================

        if (mode == StageShiftMode.TIMER) {

            String timer =
                    config.getString(
                            "stage-shift-timer"
                    );

            if (timer == null ||
                    timer.isBlank()) {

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
                        TimeParser.parseMillis(
                                timer
                        )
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

        // =====================================================
        // CLUES MODE
        // =====================================================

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

            hunt.setStageShiftClues(
                    clueLimit
            );
        }

        return true;
    }

    // =========================================================
    // LOAD STAGES
    // =========================================================

    private void loadStages(
            YamlConfiguration config,
            Hunt hunt,
            File file
    ) {

        ConfigurationSection stagesSection =
                config.getConfigurationSection(
                        "stages"
                );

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
                            .getConfigurationSection(
                                    stageId
                            );

            if (stageSection == null) {
                continue;
            }

            HuntStage stage =
                    new HuntStage(
                            stageId
                    );

            // =================================================
            // STAGE DISPLAY NAME
            // =================================================

            String displayName =
                    stageSection.getString(
                            "display-name"
                    );

            if (displayName != null &&
                    !displayName.isBlank()) {

                stage.setDisplayName(
                        displayName
                );
            }

            // =================================================
            // CLUE TIMER
            // =================================================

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

            // =================================================
            // RARITY WEIGHTS
            // =================================================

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

            // =================================================
            // CHAT GAME
            // =================================================

            ConfigurationSection chatGameSection =
                    stageSection
                            .getConfigurationSection(
                                    "chat-game"
                            );

            if (chatGameSection != null) {

                // -------------------------------------------------
                // INTERVAL
                // -------------------------------------------------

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

                // -------------------------------------------------
                // WARN TIME
                // -------------------------------------------------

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

                // -------------------------------------------------
                // DURATION
                // -------------------------------------------------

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

                // -------------------------------------------------
                // GRACE PERIOD
                // -------------------------------------------------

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

                // -------------------------------------------------
                // SELECTOR
                // -------------------------------------------------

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

            // =================================================
            // REGISTER STAGE
            // =================================================

            hunt.addStage(
                    stage
            );

            plugin.getLogger().info(
                    "Loaded stage '" +
                            stageId +
                            "' for hunt '" +
                            hunt.getId() +
                            "'."
            );
        }
    }

    // =========================================================
    // RELOAD ALL HUNTS
    // =========================================================

    /**
     * Reloads every hunt configuration.
     *
     * Any hunt that was ACTIVE before the reload
     * will be started again from its first stage.
     *
     * Inactive/completed hunts remain inactive after
     * the reload.
     */
    public void reloadAllHunts() {

        /*
         * Remember which hunts were running.
         */
        Set<String> runningHunts =
                new HashSet<>();

        for (Hunt hunt :
                huntManager.getHunts()) {

            if (hunt.getState() ==
                    HuntState.ACTIVE) {

                runningHunts.add(
                        hunt.getId()
                );
            }
        }

        /*
         * Stop and remove all existing hunts.
         */
        huntManager.clear();

        /*
         * Load every YAML file again.
         */
        loadHunts();

        /*
         * Restart hunts that were active.
         */
        for (String huntId :
                runningHunts) {

            Hunt hunt =
                    huntManager.getHunt(
                            huntId
                    );

            if (hunt == null) {

                plugin.getLogger().warning(
                        "Could not restart hunt '" +
                                huntId +
                                "' after reload because " +
                                "its configuration was not found."
                );

                continue;
            }

            HuntController controller =
                    huntManager.getController(
                            huntId
                    );

            if (controller != null) {

                controller.start();
            }
        }

        plugin.getLogger().info(
                "All hunts have been reloaded."
        );
    }

    // =========================================================
    // RELOAD ONE HUNT
    // =========================================================

    /**
     * Reloads one specific hunt.
     *
     * Other hunts are completely untouched.
     *
     * If this hunt was active before the reload,
     * it will start again from its first stage.
     *
     * @param huntId Hunt ID
     * @return true if the hunt was successfully reloaded
     */
    public boolean reloadHunt(
            String huntId
    ) {

        if (huntId == null ||
                huntId.isBlank()) {

            return false;
        }

        huntId =
                huntId.toLowerCase();

        /*
         * Find the hunt YAML file.
         */
        File file =
                new File(
                        plugin.getDataFolder(),
                        "items/" +
                                huntId +
                                ".yml"
                );

        /*
         * Configuration file does not exist.
         */
        if (!file.exists() ||
                !file.isFile()) {

            return false;
        }

        /*
         * Remember whether the old hunt
         * was running.
         */
        Hunt oldHunt =
                huntManager.getHunt(
                        huntId
                );

        boolean wasRunning =
                oldHunt != null &&
                        oldHunt.getState() ==
                                HuntState.ACTIVE;

        /*
         * Remove the old hunt.
         *
         * This stops its controller and
         * schedulers.
         */
        if (oldHunt != null) {

            huntManager.removeHunt(
                    huntId
            );
        }

        /*
         * Load the updated YAML.
         */
        loadHunt(
                file
        );

        /*
         * Verify that it loaded successfully.
         */
        Hunt newHunt =
                huntManager.getHunt(
                        huntId
                );

        if (newHunt == null) {

            plugin.getLogger().warning(
                    "Failed to reload hunt '" +
                            huntId +
                            "'."
            );

            return false;
        }

        /*
         * Restart only if it was running
         * before the reload.
         */
        if (wasRunning) {

            HuntController controller =
                    huntManager.getController(
                            huntId
                    );

            if (controller != null) {

                controller.start();
            }
        }

        plugin.getLogger().info(
                "Reloaded hunt '" +
                        huntId +
                        "'."
        );

        return true;
    }
}
