package com.example.happyhabits.model;

public class Habit {
    private int id;
    private String name;
    private String vizType;
    private String description;
    private String goal;
    private String imageResourceName;

    public Habit(int id, String name, String vizType, String description, String goal, String imageResourceName) {
        this.id = id;
        this.name = name;
        this.vizType = vizType;
        this.description = description;
        this.goal = goal;
        this.imageResourceName = imageResourceName;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getVizType() {
        return vizType;
    }

    public String getDescription() {
        return description;
    }

    public String getGoal() {
        return goal;
    }

    public String getImageResourceName() {
        return imageResourceName;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setVizType(String vizType) {
        this.vizType = vizType;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setGoal(String goal) {
        this.goal = goal;
    }

    public void setImageResourceName(String imageResourceName) {
        this.imageResourceName = imageResourceName;
    }

    @Override
    public String toString() {
        return name;
    }
}