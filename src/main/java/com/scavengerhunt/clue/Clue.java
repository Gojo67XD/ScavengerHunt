package com.scavengerhunt.clue;

public class Clue {

    private final String rarity;
    private final String text;

    public Clue(String rarity, String text) {
        this.rarity = rarity;
        this.text = text;
    }

    public String getRarity() {
        return rarity;
    }

    public String getText() {
        return text;
    }
}
