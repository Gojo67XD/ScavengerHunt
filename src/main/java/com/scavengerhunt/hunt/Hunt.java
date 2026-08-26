package com.scavengerhunt.hunt;

import com.scavengerhunt.clue.ClueSet;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Hunt {

    private final String id;
    private final String displayName;
    private String chatLinkingWord;

    private HuntState state;
    private HuntStage currentStage;

    private final Map<String, HuntStage> stages;

    // Stage progression configuration
    private StageShiftMode stageShiftMode;
    private long stageShiftTimerMillis;
    private int stageShiftClues;

    // Runtime stage data
    private int cluesSentThisStage;
    private long stageStartedAt;

    // Treasure data
    private TreasureLocation treasureLocation;

    // Reward commands
    private final List<String> rewardCommands;

    // Clue data
    private ClueSet clueSet;

    public Hunt(String id, String displayName) {

        this.id = id;
        this.displayName = displayName;
        this.chatLinkingWord = displayName;

        this.state = HuntState.INACTIVE;

        this.stages = new LinkedHashMap<>();

        this.stageShiftMode = StageShiftMode.MANUAL;
        this.stageShiftTimerMillis = 0;
        this.stageShiftClues = 0;

        this.cluesSentThisStage = 0;
        this.stageStartedAt = 0;

        this.treasureLocation = null;

        this.rewardCommands = new ArrayList<>();

        this.clueSet = new ClueSet();
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getChatLinkingWord() {
    return chatLinkingWord;
    }

    public void setChatLinkingWord(
        String chatLinkingWord
    ){

        if (chatLinkingWord == null ||
            chatLinkingWord.isBlank()) {

           this.chatLinkingWord = displayName;
            return;
         }
       this.chatLinkingWord = chatLinkingWord;
    }
    
   

    public HuntState getState() {
        return state;
    }

    public void setState(HuntState state) {
        this.state = state;
    }

    public HuntStage getCurrentStage() {
        return currentStage;
    }

    public void setCurrentStage(HuntStage currentStage) {
        this.currentStage = currentStage;
    }

    // -------------------------
    // Stage management
    // -------------------------

    public void addStage(HuntStage stage) {

        stages.put(stage.getId(), stage);

        if (currentStage == null) {
            currentStage = stage;
        }
    }

    public HuntStage getStage(String stageId) {
        return stages.get(stageId);
    }

    public Collection<HuntStage> getStages() {
        return stages.values();
    }

    public int getStageCount() {
        return stages.size();
    }

    // -------------------------
    // Stage progression
    // -------------------------

    public StageShiftMode getStageShiftMode() {
        return stageShiftMode;
    }

    public void setStageShiftMode(StageShiftMode stageShiftMode) {
        this.stageShiftMode = stageShiftMode;
    }

    public long getStageShiftTimerMillis() {
        return stageShiftTimerMillis;
    }

    public void setStageShiftTimerMillis(long stageShiftTimerMillis) {
        this.stageShiftTimerMillis = stageShiftTimerMillis;
    }

    public int getStageShiftClues() {
        return stageShiftClues;
    }

    public void setStageShiftClues(int stageShiftClues) {
        this.stageShiftClues = stageShiftClues;
    }

    // -------------------------
    // Runtime stage data
    // -------------------------

    public int getCluesSentThisStage() {
        return cluesSentThisStage;
    }

    public void incrementCluesSentThisStage() {
        this.cluesSentThisStage++;
    }

    public void resetCluesSentThisStage() {
        this.cluesSentThisStage = 0;
    }

    public long getStageStartedAt() {
        return stageStartedAt;
    }

    public void setStageStartedAt(long stageStartedAt) {
        this.stageStartedAt = stageStartedAt;
    }

    // -------------------------
    // Treasure data
    // -------------------------

    public TreasureLocation getTreasureLocation() {
        return treasureLocation;
    }

    public void setTreasureLocation(
            TreasureLocation treasureLocation
    ) {
        this.treasureLocation = treasureLocation;
    }

    public boolean hasTreasureLocation() {
        return treasureLocation != null;
    }

    // -------------------------
    // Reward commands
    // -------------------------

    public List<String> getRewardCommands() {
        return rewardCommands;
    }

    public void setRewardCommands(
            List<String> commands
    ) {
        rewardCommands.clear();

        if (commands != null) {
            rewardCommands.addAll(commands);
        }
    }

    // -------------------------
    // Clue data
    // -------------------------

    public ClueSet getClueSet() {
        return clueSet;
    }

    public void setClueSet(ClueSet clueSet) {

        if (clueSet == null) {
            this.clueSet = new ClueSet();
            return;
        }

        this.clueSet = clueSet;
    }
}