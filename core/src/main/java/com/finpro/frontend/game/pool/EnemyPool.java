package com.finpro.frontend.game.pool;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector2;
import com.finpro.frontend.game.entities.EnemyTank;
import com.finpro.frontend.game.entities.Shape;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Object Pool pattern implementation for managing EnemyTank objects
 * This allows enemy tanks to respawn in the game after being destroyed
 */
public class EnemyPool {
    private List<EnemyTank> availableEnemies;
    private List<EnemyTank> activeEnemies;
    private int maxPoolSize;
    private Random random;
    private float worldWidth, worldHeight;
    
    // Cooldown system for enemy respawning
    private boolean respawnCooldownActive = false;
    private float respawnCooldownTimer = 0f;
    private static final float RESPAWN_COOLDOWN_DURATION = 15f; // 15 seconds cooldown
    
    public EnemyPool(int initialSize, int maxPoolSize, float worldWidth, float worldHeight) {
        this.availableEnemies = new ArrayList<>();
        this.activeEnemies = new ArrayList<>();
        this.maxPoolSize = maxPoolSize;
        this.random = new Random();
        this.worldWidth = worldWidth;
        this.worldHeight = worldHeight;
        
        // Pre-populate the pool with objects
        for (int i = 0; i < initialSize; i++) {
            // Create enemies with default parameters
            EnemyTank enemy = new EnemyTank(0, 0, worldWidth, worldHeight);
            availableEnemies.add(enemy);
        }
    }
    
    public EnemyTank acquire(float x, float y) {
        EnemyTank enemy;
        
        if (!availableEnemies.isEmpty()) {
            // Reuse an existing enemy
            enemy = availableEnemies.remove(availableEnemies.size() - 1);
            // Reset the enemy with new parameters
            enemy.setPosition(x, y);
            enemy.setCurrentHealth(enemy.getMaxHealth()); // Reset health
        } else if (availableEnemies.size() + activeEnemies.size() < maxPoolSize) {
            // Create a new enemy if pool size allows
            enemy = new EnemyTank(x, y, worldWidth, worldHeight);
        } else {
            // Pool is full, return null
            return null;
        }
        
        activeEnemies.add(enemy);
        return enemy;
    }
    
    public EnemyTank acquireAtFurthestPosition(float playerX, float playerY) {
        // Generate position at the furthest distance from the player
        float x, y;
        
        // Find the furthest corner from the player
        float distToTopLeft = (float) Math.sqrt(Math.pow(0 - playerX, 2) + Math.pow(0 - playerY, 2));
        float distToTopRight = (float) Math.sqrt(Math.pow(worldWidth - playerX, 2) + Math.pow(0 - playerY, 2));
        float distToBottomLeft = (float) Math.sqrt(Math.pow(0 - playerX, 2) + Math.pow(worldHeight - playerY, 2));
        float distToBottomRight = (float) Math.sqrt(Math.pow(worldWidth - playerX, 2) + Math.pow(worldHeight - playerY, 2));
        
        float maxDist = Math.max(Math.max(distToTopLeft, distToTopRight), Math.max(distToBottomLeft, distToBottomRight));
        
        // Choose the corner that's furthest from player
        if (maxDist == distToTopLeft) {
            x = 50; y = 50;  // Top-left corner with margin
        } else if (maxDist == distToTopRight) {
            x = worldWidth - 50; y = 50;  // Top-right corner with margin
        } else if (maxDist == distToBottomLeft) {
            x = 50; y = worldHeight - 50;  // Bottom-left corner with margin
        } else {
            x = worldWidth - 50; y = worldHeight - 50;  // Bottom-right corner with margin
        }
        
        return acquire(x, y);
    }
    
    public EnemyTank acquireAtRandomShape(List<Shape> shapes, float playerX, float playerY) {
        if (shapes.isEmpty()) {
            // If no shapes available, fall back to furthest position from player
            return acquireAtFurthestPosition(playerX, playerY);
        }
        
        // Find a random shape that's not too close to the player
        List<Shape> suitableShapes = new ArrayList<>();
        for (Shape shape : shapes) {
            float distToPlayer = (float) Math.sqrt(Math.pow(shape.getPosition().x - playerX, 2) + Math.pow(shape.getPosition().y - playerY, 2));
            // Only consider shapes that are at least 300 units away from player
            if (distToPlayer > 300) {
                suitableShapes.add(shape);
            }
        }
        
        if (suitableShapes.isEmpty()) {
            // If no suitable shapes found, fall back to furthest position from player
            return acquireAtFurthestPosition(playerX, playerY);
        }
        
        // Select a random suitable shape
        Shape randomShape = suitableShapes.get(random.nextInt(suitableShapes.size()));
        Vector2 shapePos = randomShape.getPosition();
        
        // Spawn enemy near the shape (with some random offset)
        float offsetX = (random.nextFloat() - 0.5f) * 100f; // -50 to 50
        float offsetY = (random.nextFloat() - 0.5f) * 100f; // -50 to 50
        
        float spawnX = Math.max(50, Math.min(worldWidth - 50, shapePos.x + offsetX));
        float spawnY = Math.max(50, Math.min(worldHeight - 50, shapePos.y + offsetY));
        
        return acquire(spawnX, spawnY);
    }
    
    public void release(EnemyTank enemy) {
        if (activeEnemies.remove(enemy) && availableEnemies.size() < maxPoolSize) {
            // The enemy is reset to default state, just return to pool
            availableEnemies.add(enemy);
            
            // Activate respawn cooldown if it's not already active
            if (!respawnCooldownActive) {
                respawnCooldownActive = true;
                respawnCooldownTimer = 0f;
            }
        }
    }
    
    public void update(float deltaTime) {
        // Update all active enemies
        for (int i = activeEnemies.size() - 1; i >= 0; i--) {
            EnemyTank enemy = activeEnemies.get(i);
            enemy.update(deltaTime);
        }
        
        // Update respawn cooldown timer if active
        if (respawnCooldownActive) {
            respawnCooldownTimer += deltaTime;
            
            // Check if cooldown has expired
            if (respawnCooldownTimer >= RESPAWN_COOLDOWN_DURATION) {
                respawnCooldownActive = false;
                respawnCooldownTimer = 0f;
            }
        }
    }
    
    public List<EnemyTank> getActiveEnemies() {
        return activeEnemies;
    }
    
    public int getAvailableCount() {
        return availableEnemies.size();
    }
    
    public int getActiveCount() {
        return activeEnemies.size();
    }
    
    public int getTotalCount() {
        return availableEnemies.size() + activeEnemies.size();
    }
    
    public boolean isRespawnReady() {
        return !respawnCooldownActive;
    }
    
    public void resetRespawnCooldown() {
        respawnCooldownActive = false;
        respawnCooldownTimer = 0f;
    }
}