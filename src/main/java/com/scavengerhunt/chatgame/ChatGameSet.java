package com.scavengerhunt.chatgame;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ChatGameSet {

    private final List<ChatGame> trivia;
    private final List<ChatGame> fillInBlank;
    private final List<ChatGame> unscramble;
    private final List<ChatGame> typeSpeed;
    private final List<ChatGame> math;

    public ChatGameSet() {

        this.trivia = new ArrayList<>();
        this.fillInBlank = new ArrayList<>();
        this.unscramble = new ArrayList<>();
        this.typeSpeed = new ArrayList<>();
        this.math = new ArrayList<>();
    }

    public List<ChatGame> getTrivia() {
        return Collections.unmodifiableList(trivia);
    }

    public List<ChatGame> getFillInBlank() {
        return Collections.unmodifiableList(fillInBlank);
    }

    public List<ChatGame> getUnscramble() {
        return Collections.unmodifiableList(unscramble);
    }

    public List<ChatGame> getTypeSpeed() {
        return Collections.unmodifiableList(typeSpeed);
    }

    public List<ChatGame> getMath() {
        return Collections.unmodifiableList(math);
    }

    public void addTrivia(ChatGame game) {
        trivia.add(game);
    }

    public void addFillInBlank(ChatGame game) {
        fillInBlank.add(game);
    }

    public void addUnscramble(ChatGame game) {
        unscramble.add(game);
    }

    public void addTypeSpeed(ChatGame game) {
        typeSpeed.add(game);
    }

    public void addMath(ChatGame game) {
        math.add(game);
    }

    public boolean isEmpty() {

        return trivia.isEmpty()
                && fillInBlank.isEmpty()
                && unscramble.isEmpty()
                && typeSpeed.isEmpty()
                && math.isEmpty();
    }

    public int getTotalCount() {

        return trivia.size()
                + fillInBlank.size()
                + unscramble.size()
                + typeSpeed.size()
                + math.size();
    }
}
