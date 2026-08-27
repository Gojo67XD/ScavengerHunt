package com.scavengerhunt.chatgame;

/**
 * Represents the runtime state of a chat-game cycle.
 */
public enum ChatGameState {

    /**
     * No chat-game is currently running.
     */
    IDLE,

    /**
     * The warning has been sent and the plugin
     * is waiting for the configured warning time.
     */
    WARNING,

    /**
     * The actual challenge is currently active
     * and player answers should be accepted.
     */
    ACTIVE
}