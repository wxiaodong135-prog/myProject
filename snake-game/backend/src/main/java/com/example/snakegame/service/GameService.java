package com.example.snakegame.service;

import com.example.snakegame.model.*;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class GameService {
    private static final int BOARD_WIDTH = 30;
    private static final int BOARD_HEIGHT = 20;
    private static final int FOOD_COUNT = 5;
    
    private GameState gameState;
    private Random random = new Random();
    private List<String> deadSnakes = new ArrayList<>();
    
    @PostConstruct
    public void init() {
        gameState = new GameState(BOARD_WIDTH, BOARD_HEIGHT);
        gameState.setSnakes(new ConcurrentHashMap<>());
        gameState.setFoods(new ArrayList<>());
        gameState.setGameRunning(false);
        deadSnakes.clear();
    }
    
    public GameState getGameState() {
        return gameState;
    }
    
    public void startGame() {
        gameState.setGameRunning(true);
        deadSnakes.clear();
        // 重置所有蛇的状态
        for (Snake snake : gameState.getSnakes().values()) {
            snake.setAlive(true);
            snake.setScore(0);
            // 重新生成初始位置
            Point startPosition = generateStartPosition();
            snake.getBody().clear();
            snake.getBody().add(startPosition);
            snake.setDirection(Direction.RIGHT);
        }
        generateFood();
    }
    
    public void stopGame() {
        gameState.setGameRunning(false);
    }
    
    public Snake addSnake(String id, String name) {
        // 创建蛇的初始位置，确保不与其他蛇重叠
        Point startPosition = generateStartPosition();
        Snake snake = new Snake(id, name, startPosition);
        gameState.getSnakes().put(id, snake);
        return snake;
    }
    
    public void removeSnake(String id) {
        gameState.getSnakes().remove(id);
    }
    
    public void updateSnakeDirection(String id, Direction direction) {
        Snake snake = gameState.getSnakes().get(id);
        if (snake != null && snake.isAlive() && gameState.isGameRunning()) {
            // 防止蛇反向移动
            if (!isOppositeDirection(snake.getDirection(), direction)) {
                snake.setDirection(direction);
            }
        }
    }
    
    public void updateGame() {
        if (!gameState.isGameRunning()) return;
        
        // 移动所有存活的蛇
        for (Snake snake : gameState.getSnakes().values()) {
            if (snake.isAlive()) {
                snake.move();
                checkCollisions(snake);
            }
        }
        
        // 检查是否需要生成更多食物
        if (gameState.getFoods().size() < FOOD_COUNT) {
            generateFood();
        }
        
        // 检查是否所有蛇都死了
        boolean allDead = true;
        for (Snake snake : gameState.getSnakes().values()) {
            if (snake.isAlive()) {
                allDead = false;
                break;
            }
        }
        
        if (allDead && !gameState.getSnakes().isEmpty()) {
            gameState.setGameRunning(false);
        }
    }
    
    private void checkCollisions(Snake snake) {
        Point head = snake.getHead();
        
        // 检查边界碰撞
        if (head.getX() < 0 || head.getX() >= gameState.getWidth() || 
            head.getY() < 0 || head.getY() >= gameState.getHeight()) {
            snake.setAlive(false);
            deadSnakes.add(snake.getName() + " 撞墙了");
            return;
        }
        
        // 检查自身碰撞
        Iterator<Point> iterator = snake.getBody().iterator();
        // 跳过头部
        if (iterator.hasNext()) iterator.next();
        while (iterator.hasNext()) {
            Point bodyPart = iterator.next();
            if (head.equals(bodyPart)) {
                snake.setAlive(false);
                deadSnakes.add(snake.getName() + " 撞到自己了");
                return;
            }
        }
        
        // 检查与其他蛇的碰撞
        for (Snake otherSnake : gameState.getSnakes().values()) {
            if (otherSnake == snake) continue;
            
            for (Point bodyPart : otherSnake.getBody()) {
                if (head.equals(bodyPart)) {
                    snake.setAlive(false);
                    deadSnakes.add(snake.getName() + " 撞到 " + otherSnake.getName() + " 了");
                    return;
                }
            }
        }
        
        // 检查食物碰撞
        Iterator<Food> foodIterator = gameState.getFoods().iterator();
        while (foodIterator.hasNext()) {
            Food food = foodIterator.next();
            if (head.equals(food.getPosition())) {
                snake.grow();
                foodIterator.remove();
                generateFood();
                break;
            }
        }
    }
    
    private void generateFood() {
        if (!gameState.isGameRunning()) return;
        
        while (gameState.getFoods().size() < FOOD_COUNT) {
            int x = random.nextInt(gameState.getWidth());
            int y = random.nextInt(gameState.getHeight());
            Point position = new Point(x, y);
            
            // 确保食物不在蛇身上
            boolean onSnake = false;
            for (Snake snake : gameState.getSnakes().values()) {
                for (Point bodyPart : snake.getBody()) {
                    if (bodyPart.equals(position)) {
                        onSnake = true;
                        break;
                    }
                }
                if (onSnake) break;
            }
            
            if (!onSnake) {
                Food food = new Food(position, 10);
                gameState.getFoods().add(food);
            }
        }
    }
    
    private Point generateStartPosition() {
        int maxAttempts = 100; // 最大尝试次数
        int attempts = 0;
        
        while (attempts < maxAttempts) {
            // 随机生成位置
            int x = random.nextInt(gameState.getWidth() - 4) + 2;
            int y = random.nextInt(gameState.getHeight() - 4) + 2;
            Point position = new Point(x, y);
            
            // 检查是否与其他蛇重叠
            boolean overlap = false;
            for (Snake snake : gameState.getSnakes().values()) {
                for (Point bodyPart : snake.getBody()) {
                    // 检查周围区域是否安全
                    if (Math.abs(bodyPart.getX() - position.getX()) <= 2 && 
                        Math.abs(bodyPart.getY() - position.getY()) <= 2) {
                        overlap = true;
                        break;
                    }
                }
                if (overlap) break;
            }
            
            if (!overlap) {
                return position;
            }
            
            attempts++;
        }
        
        // 如果随机生成失败，寻找第一个可用位置
        for (int x = 2; x < gameState.getWidth() - 2; x++) {
            for (int y = 2; y < gameState.getHeight() - 2; y++) {
                Point position = new Point(x, y);
                boolean overlap = false;
                
                for (Snake snake : gameState.getSnakes().values()) {
                    for (Point bodyPart : snake.getBody()) {
                        if (Math.abs(bodyPart.getX() - position.getX()) <= 2 && 
                            Math.abs(bodyPart.getY() - position.getY()) <= 2) {
                            overlap = true;
                            break;
                        }
                    }
                    if (overlap) break;
                }
                
                if (!overlap) {
                    return position;
                }
            }
        }
        
        // 最坏情况下返回默认位置
        return new Point(5, 5);
    }
    
    private boolean isOppositeDirection(Direction current, Direction newDirection) {
        switch (current) {
            case UP:
                return newDirection == Direction.DOWN;
            case DOWN:
                return newDirection == Direction.UP;
            case LEFT:
                return newDirection == Direction.RIGHT;
            case RIGHT:
                return newDirection == Direction.LEFT;
            default:
                return false;
        }
    }
    
    public List<String> getDeadSnakes() {
        return new ArrayList<>(deadSnakes);
    }
    
    public void clearDeadSnakes() {
        deadSnakes.clear();
    }
}