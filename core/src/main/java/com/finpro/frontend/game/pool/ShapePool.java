package com.finpro.frontend.game.pool;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector2;
import com.finpro.frontend.game.entities.Shape;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Object Pool pattern implementation for managing Shape objects
 * This allows shapes to respawn in the game after being destroyed
 */
public class ShapePool {
    private List<Shape> availableShapes;
    private List<Shape> activeShapes;
    private int maxPoolSize;
    private Random random;
    
    public ShapePool(int initialSize, int maxPoolSize) {
        this.availableShapes = new ArrayList<>();
        this.activeShapes = new ArrayList<>();
        this.maxPoolSize = maxPoolSize;
        this.random = new Random();
        
        // Pre-populate the pool with objects
        for (int i = 0; i < initialSize; i++) {
            // Create shapes with default parameters
            Color color = new Color(random.nextFloat(), random.nextFloat(), 1f, 1f);
            Shape shape = new Shape(0, 0, 20 + random.nextFloat() * 30,
                                   color,
                                   3 + random.nextInt(6));
            availableShapes.add(shape);
        }
    }
    
    public Shape acquire(float x, float y, float radius, Color color, int sides) {
        Shape shape;
        
        if (!availableShapes.isEmpty()) {
            // Reuse an existing shape
            shape = availableShapes.remove(availableShapes.size() - 1);
            // Reset the shape with new parameters
            shape.reset(x, y, radius, color, sides);
        } else if (availableShapes.size() + activeShapes.size() < maxPoolSize) {
            // Create a new shape if pool size allows
            shape = new Shape(x, y, radius, color, sides);
        } else {
            // Pool is full, return null
            return null;
        }
        
        activeShapes.add(shape);
        return shape;
    }
    
    public Shape acquireRandom(float worldWidth, float worldHeight, float playerX, float playerY, float minDistanceFromPlayer) {
        // Generate random position that's not too close to the player
        float x, y;
        float distanceToPlayer;
        
        do {
            x = random.nextFloat() * worldWidth;
            y = random.nextFloat() * worldHeight;
            distanceToPlayer = (float) Math.sqrt(Math.pow(x - playerX, 2) + Math.pow(y - playerY, 2));
        } while (distanceToPlayer < minDistanceFromPlayer);
        
        // Generate random properties
        float radius = 20 + random.nextFloat() * 30;
        int sides = 3 + random.nextInt(6);
        Color color = new Color(random.nextFloat(), random.nextFloat(), random.nextFloat(), 1f);
        
        return acquire(x, y, radius, color, sides);
    }
    
    public void release(Shape shape) {
        if (activeShapes.remove(shape) && availableShapes.size() < maxPoolSize) {
            // The shape is already reset to default state, just return to pool
            availableShapes.add(shape);
        }
    }
    
    public void update(float deltaTime) {
        // Update all active shapes (shapes don't typically have update logic, but this is for consistency)
        for (int i = activeShapes.size() - 1; i >= 0; i--) {
            Shape shape = activeShapes.get(i);
            shape.update(deltaTime);
        }
    }
    
    public List<Shape> getActiveShapes() {
        return activeShapes;
    }
    
    public int getAvailableCount() {
        return availableShapes.size();
    }
    
    public int getActiveCount() {
        return activeShapes.size();
    }
    
    public int getTotalCount() {
        return availableShapes.size() + activeShapes.size();
    }
}