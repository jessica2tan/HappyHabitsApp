// HabitScore.java
package com.example.happyhabits.model; // Adjust package name as needed

public class HabitScore {
    private int scoreId;
    private int habitIdFk;
    private String habitName;
    private int score;
    private String explanation;
    private String timestamp;

    public HabitScore(int scoreId, int habitIdFk, String habitName, int score, String explanation, String timestamp) {
        this.scoreId = scoreId;
        this.habitIdFk = habitIdFk;
        this.habitName = habitName;
        this.score = score;
        this.explanation = explanation;
        this.timestamp = timestamp;
    }

    // Getters
    public int getScoreId() { return scoreId; }
    public int getHabitIdFk() { return habitIdFk; }
    public String getHabitName() { return habitName; }
    public int getScore() { return score; }
    public String getExplanation() { return explanation; }
    public String getTimestamp() { return timestamp; }

    @Override
    public String toString() {
        return "HabitScore{scoreId=" + scoreId + ", habitIdFk=" + habitIdFk + ", score=" + score + ", ts='" + timestamp + "'}";
    }
}