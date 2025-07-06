package com.example.happyhabits.model; // Or your preferred package for models

public class ChatMessage {
    public enum Sender {
        USER, AI
    }

    private String message;
    private Sender sender;
    private long timestamp;

    public ChatMessage(String message, Sender sender) {
        this.message = message;
        this.sender = sender;
        this.timestamp = System.currentTimeMillis();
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
}