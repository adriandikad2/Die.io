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
    protected float currentCooldown;
    private Vector2 targetPosition;
    
    public Tank(float x, float y, float radius, Color color) {
        super(x, y, radius, color);
        this.speed = 100f;
        this.maxHealth = 100f;
        this.health = maxHealth;
        this.barrels = new ArrayList<>();
        this.barrelCooldown = 0.3f; // Fire rate: 1 bullet per 0.3 seconds (around 3.3 bullets per second)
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
        if (canShoot()) {
            // Reset cooldown to control fire rate
            currentCooldown = barrelCooldown;
            // In a real implementation, this would create a bullet
            // For now, we just set the cooldown
        }
    }
    
    public float getCurrentCooldown() {
        return currentCooldown;
    }
    
    public boolean canShoot() {
        return currentCooldown <= 0;
    }
    
    public void resetCooldown() {
        currentCooldown = barrelCooldown;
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
        shapeRenderer.setColor(Color.GRAY);
        for (Barrel barrel : barrels) {
            // Calculate barrel position based on tank rotation
            float barrelX = position.x + (float)(barrel.offsetX * Math.cos(Math.toRadians(this.rotation)) - 
                        barrel.offsetY * Math.sin(Math.toRadians(this.rotation)));
            float barrelY = position.y + (float)(barrel.offsetX * Math.sin(Math.toRadians(this.rotation)) + 
                        barrel.offsetY * Math.cos(Math.toRadians(this.rotation)));
            
            // Calculate end point of barrel
            float endX = barrelX + barrel.length * (float)Math.cos(Math.toRadians(this.rotation + barrel.rotation));
            float endY = barrelY + barrel.length * (float)Math.sin(Math.toRadians(this.rotation + barrel.rotation));
            
            // Draw barrel as a thick rectangle for better visual
            drawBarrelRect(shapeRenderer, barrelX, barrelY, endX, endY, barrel.width);
        }
    }
    
    private void drawBarrelRect(ShapeRenderer shapeRenderer, float startX, float startY, float endX, float endY, float thickness) {
        // Calculate the direction of the barrel
        float dirX = endX - startX;
        float dirY = endY - startY;
        float length = (float) Math.sqrt(dirX * dirX + dirY * dirY);
        
        if (length == 0) return;
        
        // Normalize direction
        dirX /= length;
        dirY /= length;
        
        // Draw barrel as multiple circles along its length for smooth appearance
        for (float t = 0; t <= length; t += 1) {
            float x = startX + dirX * t;
            float y = startY + dirY * t;
            
            // Draw circles to create a thick barrel effect
            shapeRenderer.circle(x, y, thickness / 2);
        }
    }
    
    // Inner class for barrels
    public static class Barrel {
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
    
    // Method to get barrel end position for shooting
    public Vector2 getBarrelEndPosition() {
        if (barrels.isEmpty()) {
            // If no barrel, shoot from center
            return position.cpy();
        }
        
        // Get the first barrel
        Barrel barrel = barrels.get(0);
        
        // Calculate barrel start position based on tank rotation
        float barrelX = position.x + (float)(barrel.offsetX * Math.cos(Math.toRadians(this.rotation)) - 
                    barrel.offsetY * Math.sin(Math.toRadians(this.rotation)));
        float barrelY = position.y + (float)(barrel.offsetX * Math.sin(Math.toRadians(this.rotation)) + 
                    barrel.offsetY * Math.cos(Math.toRadians(this.rotation)));
        
        // Calculate barrel end point
        float endX = barrelX + barrel.length * (float)Math.cos(Math.toRadians(this.rotation + barrel.rotation));
        float endY = barrelY + barrel.length * (float)Math.sin(Math.toRadians(this.rotation + barrel.rotation));
        
        return new Vector2(endX, endY);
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
    
    public float getBarrelCooldown() {
        return barrelCooldown;
    }
    
    public void setBarrelCooldown(float cooldown) {
        this.barrelCooldown = cooldown;
    }
}