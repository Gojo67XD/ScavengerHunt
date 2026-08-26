package com.scavengerhunt.clue;

import com.scavengerhunt.hunt.HuntStage;

import java.util.List;
import java.util.Random;

public class ClueSelector {

    private final Random random;

    public ClueSelector() {
        this.random = new Random();
    }

    /**
     * Selects a clue in two steps:
     *
     * 1. Select a rarity using the stage rarity weights.
     * 2. Select an unused clue from that rarity's pool.
     *
     * Each rarity has its own independent uniqueness cycle.
     */
    public Clue selectClue(
            ClueSet clueSet,
            HuntStage stage
    ) {

        if (clueSet == null ||
                stage == null ||
                clueSet.isEmpty()) {

            return null;
        }

        // -------------------------
        // Step 1: Select rarity
        // -------------------------

        String rarity =
                selectRarity(stage);

        if (rarity == null) {
            return null;
        }

        // -------------------------
        // Step 2: Get that rarity's pool
        // -------------------------

        List<Clue> clues =
                getRarityClues(
                        clueSet,
                        rarity
                );

        if (clues.isEmpty()) {
            return null;
        }

        // -------------------------
        // Step 3: Get unused clues
        // -------------------------

        List<Clue> unusedClues =
                clues.stream()
                        .filter(clue ->
                                !stage.hasUsedClue(clue)
                        )
                        .toList();

        /*
         * This rarity's pool has been exhausted.
         *
         * IMPORTANT:
         * We reset ONLY this rarity.
         *
         * Common does not affect Rare.
         * Rare does not affect Legendary.
         * Legendary does not affect Common.
         */
        if (unusedClues.isEmpty()) {

            resetRarity(
                    stage,
                    rarity
            );

            unusedClues =
                    clues;
        }

        if (unusedClues.isEmpty()) {
            return null;
        }

        // -------------------------
        // Step 4: Random clue
        // -------------------------

        Clue selected =
                unusedClues.get(
                        random.nextInt(
                                unusedClues.size()
                        )
                );

        stage.markClueUsed(selected);

        return selected;
    }

    /**
     * Selects a rarity according to the
     * configured rarity weights.
     *
     * Example:
     *
     * Common = 30
     * Rare = 30
     * Legendary = 40
     *
     * Total = 100
     *
     * Therefore:
     * Common     = 30%
     * Rare       = 30%
     * Legendary  = 40%
     */
    private String selectRarity(
            HuntStage stage
    ) {

        int commonWeight =
                Math.max(
                        0,
                        stage.getCommonWeight()
                );

        int rareWeight =
                Math.max(
                        0,
                        stage.getRareWeight()
                );

        int legendaryWeight =
                Math.max(
                        0,
                        stage.getLegendaryWeight()
                );

        int totalWeight =
                commonWeight
                        + rareWeight
                        + legendaryWeight;

        if (totalWeight <= 0) {
            return null;
        }

        int roll =
                random.nextInt(totalWeight);

        if (roll < commonWeight) {
            return "common";
        }

        roll -= commonWeight;

        if (roll < rareWeight) {
            return "rare";
        }

        return "legendary";
    }

    /**
     * Returns the clue list belonging to one rarity.
     */
    private List<Clue> getRarityClues(
            ClueSet clueSet,
            String rarity
    ) {

        return switch (rarity) {

            case "common" ->
                    clueSet.getCommon();

            case "rare" ->
                    clueSet.getRare();

            case "legendary" ->
                    clueSet.getLegendary();

            default ->
                    List.of();
        };
    }

    /**
     * Resets only the selected rarity's
     * uniqueness cycle.
     */
    private void resetRarity(
            HuntStage stage,
            String rarity
    ) {

        switch (rarity) {

            case "common" ->
                    stage.resetCommonClues();

            case "rare" ->
                    stage.resetRareClues();

            case "legendary" ->
                    stage.resetLegendaryClues();

            default -> {
                // Unknown rarity.
            }
        }
    }
}