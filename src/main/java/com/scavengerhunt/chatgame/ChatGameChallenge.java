package com.scavengerhunt.chatgame;

public class ChatGameChallenge {

    private final ChatGame game;

    private boolean active;
    private boolean completed;

    public ChatGameChallenge(ChatGame game) {
        this.game = game;
        this.active = false;
        this.completed = false;
    }

    public ChatGame getGame() {
        return game;
    }

    public boolean isActive() {
        return active;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void start() {

        if (completed) {
            return;
        }

        active = true;
    }

    public void complete() {

        active = false;
        completed = true;
    }

    public void cancel() {

        active = false;
    }

    /**
     * Checks whether a player's message matches
     * the configured answer.
     */
    public boolean isCorrectAnswer(String message) {

        if (!active ||
                message == null ||
                game == null ||
                game.getAnswer() == null) {

            return false;
        }

        return message
                .trim()
                .equalsIgnoreCase(
                        game.getAnswer().trim()
                );
    }
}