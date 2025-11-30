package com.finpro.frontend.game.entities;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import java.util.ArrayList;
import java.util.List;

public class Tank extends Entity {
    private float speed;
    private float health;
    private float maxHealth;
    private List<Barrel> barrels;
    private float barrelCooldown;
    private float currentCooldown;
    private Vector2 targetPosition;
    
    public Tank(float x, float y, float radius, Color color) {
        super(x, y, radius, color);
        this.speed = 100f;
        this.maxHealth = 100f;
        this.health = maxHealth;
        this.barrels = new ArrayList<>();
        this.barrelCooldown = 0.2f; // Time between shots
        this.currentCooldown = 0f;
        this.targetPosition = new Vector2(x, y);
    }
    
    public void addBarrel(float offsetX, float offsetY, float rotation, float length, float width) {
        barrels.add(new Barrel(offsetX, offsetY, rotation, length, width));
    }
    
    public void move(Vector2 direction, float deltaTime) {
        // Normalize direction and apply speed
        Vector2 normDir = direction.nor();
        Vector2 movement = new Vector2(normDir.x * speed * deltaTime, normDir.y * speed * deltaTime);
        targetPosition.add(movement);
        
        // Smoothly interpolate towards target position
        float lerpFactor = 0.1f; // Smoothing factor
        position.x = position.x + (targetPosition.x - position.x) * lerpFactor;
        position.y = position.y + (targetPosition.y - position.y) * lerpFactor;
    }
    
    // Method to set exact position (for collision responses)
    public void setPositionExact(float x, float y) {
        this.position.set(x, y);
        this.targetPosition.set(x, y);
    }
    
    public void rotate(float rotation) {
        this.rotation = rotation;
    }
    
    public void shoot() {
        if (currentCooldown <= 0) {
            for (Barrel barrel : barrels) {
                // Calculate bullet spawn position based on tank position, rotation and barrel offset
                float barrelX = position.x + (float)(barrel.offsetX * Math.cos(Math.toRadians(this.rotation)) - 
                            barrel.offsetY * Math.sin(Math.toRadians(this.rotation)));
                float barrelY = position.y + (float)(barrel.offsetX * Math.sin(Math.toRadians(this.rotation)) + 
                            barrel.offsetY * Math.cos(Math.toRadians(this.rotation)));
                
                // Calculate bullet direction based on tank rotation and barrel rotation
                float bulletDirX = (float)(Math.cos(Math.toRadians(this.rotation + barrel.rotation)));
                float bulletDirY = (float)(Math.sin(Math.toRadians(this.rotation + barrel.rotation)));
                
                // Create bullet (this would need to be handled by the game manager in practice)
                // For now, we'll just reset the cooldown
            }
            currentCooldown = barrelCooldown;
        }
    }
    
    @Override
    public void update(float deltaTime) {
        if (currentCooldown > 0) {
            currentCooldown -= deltaTime;
        }
    }
    
    @Override
    public void render(ShapeRenderer shapeRenderer) {
        // Draw tank body as filled circle
        shapeRenderer.setColor(color);
        // Draw filled circle by drawing multiple concentric circles
        for (float r = 1; r <= radius; r += 1) {
            shapeRenderer.circle(position.x, position.y, r);
        }
        
        // Draw barrels
        shapeRenderer.setColor(Color.WHITE);
        for (Barrel barrel : barrels) {
            // Calculate barrel position based on tank rotation
            float barrelX = position.x + (float)(barrel.offsetX * Math.cos(Math.toRadians(this.rotation)) - 
                        barrel.offsetY * Math.sin(Math.toRadians(this.rotation)));
            float barrelY = position.y + (float)(barrel.offsetX * Math.sin(Math.toRadians(this.rotation)) + 
                        barrel.offsetY * Math.cos(Math.toRadians(this.rotation)));
            
            // Calculate end point of barrel
            float endX = barrelX + barrel.length * (float)Math.cos(Math.toRadians(this.rotation + barrel.rotation));
            float endY = barrelY + barrel.length * (float)Math.sin(Math.toRadians(this.rotation + barrel.rotation));
            
            shapeRenderer.line(barrelX, barrelY, endX, endY);
        }
    }
    
    // Inner class for barrels
    private static class Barrel {
        float offsetX, offsetY;  // Position relative to tank center
        float rotation;          // Rotation relative to tank
        float length, width;
        
        Barrel(float offsetX, float offsetY, float rotation, float length, float width) {
            this.offsetX = offsetX;
            this.offsetY = offsetY;
            this.rotation = rotation;
            this.length = length;
            this.width = width;
        }
    }
    
    // Getters and setters
    public float getHealth() { return health; }
    public float getMaxHealth() { return maxHealth; }
    public void setMaxHealth(float maxHealth) {
        this.maxHealth = maxHealth;
        if (this.health > maxHealth) {
            this.health = maxHealth;
        }
    }
    public void setCurrentHealth(float health) {
        this.health = health;
        if (this.health > maxHealth) {
            this.health = maxHealth;
        } else if (this.health < 0) {
            this.health = 0;
        }
    }
}