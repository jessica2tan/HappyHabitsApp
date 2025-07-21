package com.example.happyhabits.model;
public class ChatMessage {
    public enum Sender {
        USER, AI
    }

    private String message;
    private Sender sender;
    private long timestamp;
    private boolean isAnimating;

    public ChatMessage(String message, Sender sender, boolean isAnimatingInitially) {
        this.message = message;
        this.sender = sender;
        this.timestamp = System.currentTimeMillis();
        this.isAnimating = isAnimatingInitially;
    }
    public ChatMessage(String message, Sender sender) {
        this(message, sender, false);
    }

    public String getMessage() {
        return message;
    }

    public Sender getSender() {
        return sender;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public boolean isAnimating() {
        return isAnimating;
    }

    public void setAnimating(boolean animating) {
        isAnimating = animating;
    }
}
