package com.scavengerhunt.hunt;

import com.scavengerhunt.clue.Clue;

import java.util.HashSet;
import java.util.Set;

public class HuntStage {

    private final String id;
    private String displayName;

    // -------------------------
    // Clue system
    // -------------------------

    private long clueTimerMillis;

    // Clue rarity weights
    private int commonWeight;
    private int rareWeight;
    private int legendaryWeight;

    /*
     * Runtime clue tracking.
     *
     * Each rarity has its own independent
     * usage cycle.
     */
    private final Set<String> usedCommonClues;
    private final Set<String> usedRareClues;
    private final Set<String> usedLegendaryClues;

    // -------------------------
    // Chat game system
    // -------------------------

    private long chatGameIntervalMillis;
    private long chatGameDurationMillis;
    private long chatGameGracePeriodMillis;
    private long chatGameWarnTimeMillis;

    private String chatGameSelector;

    public HuntStage(String id) {

        this.id = id;

        /*
         * Default display name.
         *
         * If no display-name is configured,
         * the stage ID will be used.
         */
        this.displayName = id;

        this.usedCommonClues =
                new HashSet<>();

        this.usedRareClues =
                new HashSet<>();

        this.usedLegendaryClues =
                new HashSet<>();

        /*
         * Default chat-game selector.
         */
        this.chatGameSelector = "random";
    }

    public String getId() {
        return id;
    }

    // -------------------------
    // Display name
    // -------------------------

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(
            String displayName
    ) {

        if (displayName == null ||
                displayName.isBlank()) {

            this.displayName = id;
            return;
        }

        this.displayName =
                displayName.trim();
    }

    // -------------------------
    // Clue timer
    // -------------------------

    public long getClueTimerMillis() {
        return clueTimerMillis;
    }

    public void setClueTimerMillis(
            long clueTimerMillis
    ) {
        this.clueTimerMillis =
                clueTimerMillis;
    }

    // -------------------------
    // Rarity weights
    // -------------------------

    public int getCommonWeight() {
        return commonWeight;
    }

    public void setCommonWeight(
            int commonWeight
    ) {
        this.commonWeight =
                commonWeight;
    }

    public int getRareWeight() {
        return rareWeight;
    }

    public void setRareWeight(
            int rareWeight
    ) {
        this.rareWeight =
                rareWeight;
    }

    public int getLegendaryWeight() {
        return legendaryWeight;
    }

    public void setLegendaryWeight(
            int legendaryWeight
    ) {
        this.legendaryWeight =
                legendaryWeight;
    }

    // -------------------------
    // Runtime clue tracking
    // -------------------------

    public boolean hasUsedClue(
            Clue clue
    ) {

        if (clue == null) {
            return false;
        }

        String rarity =
                clue.getRarity().toLowerCase();

        return switch (rarity) {

            case "common" ->
                    usedCommonClues.contains(
                            clue.getText()
                    );

            case "rare" ->
                    usedRareClues.contains(
                            clue.getText()
                    );

            case "legendary" ->
                    usedLegendaryClues.contains(
                            clue.getText()
                    );

            default ->
                    false;
        };
    }

    public void markClueUsed(
            Clue clue
    ) {

        if (clue == null) {
            return;
        }

        String rarity =
                clue.getRarity().toLowerCase();

        switch (rarity) {

            case "common" ->
                    usedCommonClues.add(
                            clue.getText()
                    );

            case "rare" ->
                    usedRareClues.add(
                            clue.getText()
                    );

            case "legendary" ->
                    usedLegendaryClues.add(
                            clue.getText()
                    );

            default -> {
                // Unknown rarity is ignored.
            }
        }
    }

    public int getUsedCommonClueCount() {
        return usedCommonClues.size();
    }

    public int getUsedRareClueCount() {
        return usedRareClues.size();
    }

    public int getUsedLegendaryClueCount() {
        return usedLegendaryClues.size();
    }

    public int getUsedClueCount() {

        return usedCommonClues.size()
                + usedRareClues.size()
                + usedLegendaryClues.size();
    }

    public void resetCommonClues() {
        usedCommonClues.clear();
    }

    public void resetRareClues() {
        usedRareClues.clear();
    }

    public void resetLegendaryClues() {
        usedLegendaryClues.clear();
    }

    /**
     * Resets all rarity-specific clue cycles.
     *
     * This is intended for a new stage.
     */
    public void resetUsedClues() {

        usedCommonClues.clear();
        usedRareClues.clear();
        usedLegendaryClues.clear();
    }

    // -------------------------
    // Chat game system
    // -------------------------

    public long getChatGameIntervalMillis() {
        return chatGameIntervalMillis;
    }

    public void setChatGameIntervalMillis(
            long chatGameIntervalMillis
    ) {
        this.chatGameIntervalMillis =
                chatGameIntervalMillis;
    }

    public long getChatGameWarnTimeMillis() {
        return chatGameWarnTimeMillis;
    }

    public void setChatGameWarnTimeMillis(
            long chatGameWarnTimeMillis
    ) {
        this.chatGameWarnTimeMillis =
                chatGameWarnTimeMillis;
    }

    public long getChatGameDurationMillis() {
        return chatGameDurationMillis;
    }

    public void setChatGameDurationMillis(
            long chatGameDurationMillis
    ) {
        this.chatGameDurationMillis =
                chatGameDurationMillis;
    }

    public long getChatGameGracePeriodMillis() {
        return chatGameGracePeriodMillis;
    }

    public void setChatGameGracePeriodMillis(
            long chatGameGracePeriodMillis
    ) {
        this.chatGameGracePeriodMillis =
                chatGameGracePeriodMillis;
    }

    public String getChatGameSelector() {
        return chatGameSelector;
    }

    public void setChatGameSelector(
            String chatGameSelector
    ) {

        if (chatGameSelector == null ||
                chatGameSelector.isBlank()) {

            this.chatGameSelector = "random";
            return;
        }

        this.chatGameSelector =
                chatGameSelector.trim();
    }
}