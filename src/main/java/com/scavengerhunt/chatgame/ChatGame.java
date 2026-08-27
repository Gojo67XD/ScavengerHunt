package com.scavengerhunt.chatgame;

public class ChatGame {

    private final String type;
    private final String question;
    private final String answer;

    public ChatGame(
            String type,
            String question,
            String answer
    ) {
        this.type = type;
        this.question = question;
        this.answer = answer;
    }

    public String getType() {
        return type;
    }

    public String getQuestion() {
        return question;
    }

    public String getAnswer() {
        return answer;
    }
}