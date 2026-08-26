package com.scavengerhunt.clue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ClueSet {

    private final List<Clue> common = new ArrayList<>();
    private final List<Clue> rare = new ArrayList<>();
    private final List<Clue> legendary = new ArrayList<>();

    private String linkingWord;

    public ClueSet() {
        this.linkingWord = "";
    }

    public void addClue(Clue clue) {

        switch (clue.getRarity().toLowerCase()) {

            case "common" -> common.add(clue);

            case "rare" -> rare.add(clue);

            case "legendary" -> legendary.add(clue);
        }
    }

    // -------------------------
    // Linking word
    // -------------------------

    public String getLinkingWord() {
        return linkingWord;
    }

    public void setLinkingWord(String linkingWord) {
        this.linkingWord = linkingWord;
    }

    // -------------------------
    // Clue lists
    // -------------------------

    public List<Clue> getCommon() {
        return Collections.unmodifiableList(common);
    }

    public List<Clue> getRare() {
        return Collections.unmodifiableList(rare);
    }

    public List<Clue> getLegendary() {
        return Collections.unmodifiableList(legendary);
    }

    public boolean isEmpty() {

        return common.isEmpty()
                && rare.isEmpty()
                && legendary.isEmpty();
    }
}