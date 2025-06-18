
package com.example.happyhabits.model;

public class Habit {
    private int id;
    private String name;
    private String viz;
    private String description;
    private String goal;

    public Habit(int id, String name, String viz, String description, String goal) {
        this.id = id;
        this.name = name;
        this.viz = viz;
        this.description = description;
        this.goal = goal;
    }

    // Getters (and setters if you need to modify them after creation)
    public int getId() { return id; }
    public String getName() { return name; }
    public String getViz() { return viz; }
    public String getDescription() { return description; }
    public String getGoal() { return goal; }

    @Override
    public String toString() { // For easy logging
        return "Habit{id=" + id + ", name='" + name + '\'' + ", viz='" + viz + "'}";
    }
}