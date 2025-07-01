
package com.example.happyhabits.model; // Or just com.example.happyhabits if not in a subpackage

public class Habit {
    private int id;
    private String name;
    private String viz;
    private String description;
    private String goal;
    private String imageResourceName; // <<<< THIS IS THE NEW FIELD

    // Constructor updated to include imageResourceName
    public Habit(int id, String name, String viz, String description, String goal, String imageResourceName) {
        this.id = id;
        this.name = name;
        this.viz = viz;
        this.description = description;
        this.goal = goal;
        this.imageResourceName = imageResourceName; // <<<< INITIALIZE THE NEW FIELD
    }

    // Getters for all fields
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getViz() {
        return viz;
    }

    public String getDescription() {
        return description;
    }

    public String getGoal() {
        return goal;
    }

    public String getImageResourceName() { // <<<< GETTER FOR THE NEW FIELD
        return imageResourceName;
    }

    // Optional: Setters if you need to modify habit properties after creation
    public void setId(int id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setViz(String viz) {
        this.viz = viz;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setGoal(String goal) {
        this.goal = goal;
    }

    public void setImageResourceName(String imageResourceName) { // <<<< SETTER FOR THE NEW FIELD
        this.imageResourceName = imageResourceName;
    }

    // toString() method is often useful for debugging or if you add Habits to Adapters directly
    @Override
    public String toString() {
        return name; // Or more detailed: "Habit{id=" + id + ", name='" + name + '\'' + ...
    }
}