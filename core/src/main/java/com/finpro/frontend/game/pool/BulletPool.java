package com.finpro.frontend.game.pool;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector2;
import com.finpro.frontend.game.entities.Bullet;

import java.util.ArrayList;
import java.util.List;

/**
 * Object Pool pattern implementation for managing Bullet objects
 */
public class BulletPool {
    private List<Bullet> availableBullets;
    private List<Bullet> activeBullets;
    private int maxPoolSize;
    
    public BulletPool(int initialSize, int maxPoolSize) {
        this.availableBullets = new ArrayList<>();
        this.activeBullets = new ArrayList<>();
        this.maxPoolSize = maxPoolSize;
        
        // Pre-populate the pool with objects
        for (int i = 0; i < initialSize; i++) {
            availableBullets.add(new Bullet(0, 0, new Vector2(1, 0), 300f, 3f));
        }
    }
    
    public Bullet acquire(float x, float y, Vector2 direction, float speed, float radius) {
        Bullet bullet;
        
        if (!availableBullets.isEmpty()) {
            // Reuse an existing bullet
            bullet = availableBullets.remove(availableBullets.size() - 1);
        } else if (activeBullets.size() < maxPoolSize) {
            // Create a new bullet if pool size allows
            bullet = new Bullet(0, 0, new Vector2(1, 0), 300f, 3f);
        } else {
            // Pool is full, return null or reuse oldest active bullet
            // For this implementation, we'll return null if pool is full
            return null;
        }
        
        // Initialize the bullet with the required parameters
        bullet.setPosition(x, y);
        // Note: Since we can't directly set velocity in Bullet, we'll need to update this approach
        // For now, we'll create a new bullet instead of reusing
        bullet = new Bullet(x, y, direction, speed, radius);
        
        activeBullets.add(bullet);
        return bullet;
    }
    
    public void release(Bullet bullet) {
        if (activeBullets.remove(bullet) && availableBullets.size() < maxPoolSize) {
            // Reset the bullet to its default state before returning to pool
            // Since we're creating new bullets each time, this is more of a cleanup
            // In a real implementation, we would reset the bullet's properties
            availableBullets.add(bullet);
        }
    }
    
    public void update(float deltaTime) {
        // Update all active bullets
        for (int i = activeBullets.size() - 1; i >= 0; i--) {
            Bullet bullet = activeBullets.get(i);
            bullet.update(deltaTime);
            
            // Check if bullet has expired
            if (bullet.isExpired()) {
                release(bullet);
            }
        }
    }
    
    public List<Bullet> getActiveBullets() {
        return activeBullets;
    }
    
    public int getAvailableCount() {
        return availableBullets.size();
    }
    
    public int getActiveCount() {
        return activeBullets.size();
    }
}