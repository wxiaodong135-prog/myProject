package com.example.snakegame.model;

public class Food {
    private Point position;
    private int value;
    
    // Constructors
    public Food() {}
    
    public Food(Point position, int value) {
        this.position = position;
        this.value = value;
    }
    
    // Getters and Setters
    public Point getPosition() {
        return position;
    }
    
    public void setPosition(Point position) {
        this.position = position;
    }
    
    public int getValue() {
        return value;
    }
    
    public void setValue(int value) {
        this.value = value;
    }
}