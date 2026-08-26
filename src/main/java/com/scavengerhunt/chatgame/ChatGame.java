package com.scavengerhunt.chatgame;

public class ChatGame {

    private final String question;
    private final String answer;

    public ChatGame(
            String question,
            String answer
    ) {
        this.question = question;
        this.answer = answer;
    }

    public String getQuestion() {
        return question;
    }

    public String getAnswer() {
        return answer;
    }
}