package com.example.snakegame.model;

import java.util.LinkedList;
import java.util.List;

public class Snake {
    private String id;
    private String name;
    private LinkedList<Point> body;
    private Direction direction;
    private boolean alive;
    private int score;
    
    // Constructors
    public Snake() {
        this.body = new LinkedList<>();
        this.alive = true;
        this.score = 0;
    }
    
    public Snake(String id, String name, Point startPosition) {
        this.id = id;
        this.name = name;
        this.body = new LinkedList<>();
        this.body.add(startPosition);
        this.direction = Direction.RIGHT;
        this.alive = true;
        this.score = 0;
    }
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public LinkedList<Point> getBody() {
        return body;
    }
    
    public void setBody(LinkedList<Point> body) {
        this.body = body;
    }
    
    public Direction getDirection() {
        return direction;
    }
    
    public void setDirection(Direction direction) {
        this.direction = direction;
    }
    
    public boolean isAlive() {
        return alive;
    }
    
    public void setAlive(boolean alive) {
        this.alive = alive;
    }
    
    public int getScore() {
        return score;
    }
    
    public void setScore(int score) {
        this.score = score;
    }
    
    // Methods
    public Point getHead() {
        return body.getFirst();
    }
    
    public void move() {
        if (!alive) return;
        
        Point head = getHead();
        Point newHead;
        
        switch (direction) {
            case UP:
                newHead = new Point(head.getX(), head.getY() - 1);
                break;
            case DOWN:
                newHead = new Point(head.getX(), head.getY() + 1);
                break;
            case LEFT:
                newHead = new Point(head.getX() - 1, head.getY());
                break;
            case RIGHT:
                newHead = new Point(head.getX() + 1, head.getY());
                break;
            default:
                newHead = new Point(head.getX() + 1, head.getY());
        }
        
        body.addFirst(newHead);
        body.removeLast();
    }
    
    public void grow() {
        if (!alive) return;
        
        Point tail = body.getLast();
        body.addLast(new Point(tail.getX(), tail.getY()));
        score += 10;
    }
}