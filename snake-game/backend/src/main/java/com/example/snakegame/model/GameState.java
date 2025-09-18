package com.example.snakegame.model;

import java.util.List;
import java.util.Map;

public class GameState {
    private Map<String, Snake> snakes;
    private List<Food> foods;
    private int width;
    private int height;
    private boolean gameRunning;
    
    // Constructors
    public GameState() {}
    
    public GameState(int width, int height) {
        this.width = width;
        this.height = height;
        this.gameRunning = false;
    }
    
    // Getters and Setters
    public Map<String, Snake> getSnakes() {
        return snakes;
    }
    
    public void setSnakes(Map<String, Snake> snakes) {
        this.snakes = snakes;
    }
    
    public List<Food> getFoods() {
        return foods;
    }
    
    public void setFoods(List<Food> foods) {
        this.foods = foods;
    }
    
    public int getWidth() {
        return width;
    }
    
    public void setWidth(int width) {
        this.width = width;
    }
    
    public int getHeight() {
        return height;
    }
    
    public void setHeight(int height) {
        this.height = height;
    }
    
    public boolean isGameRunning() {
        return gameRunning;
    }
    
    public void setGameRunning(boolean gameRunning) {
        this.gameRunning = gameRunning;
    }
}