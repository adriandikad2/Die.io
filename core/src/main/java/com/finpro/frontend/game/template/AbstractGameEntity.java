package com.finpro.frontend.game.template;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;

/**
 * Template pattern implementation for game entities
 * Defines the skeleton of an algorithm in an operation, deferring some steps to subclasses
 */
public abstract class AbstractGameEntity {
    protected Vector2 position;
    protected float rotation;
    protected float radius;
    protected Color color;
    protected boolean active;
    
    public AbstractGameEntity(float x, float y, float radius, Color color) {
        this.position = new Vector2(x, y);
        this.rotation = 0;
        this.radius = radius;
        this.color = color;
        this.active = true;
    }
    
    // Template method - defines the skeleton of the algorithm
    public final void processEntity(float deltaTime) {
        if (!active) return;
        
        update(deltaTime);           // Can be overridden by subclasses
        checkBounds();              // Can be overridden by subclasses
        handleCollisions();         // Can be overridden by subclasses
    }
    
    // These methods can be overridden by subclasses
    protected void update(float deltaTime) {
        // Default update behavior, can be overridden
    }
    
    protected void checkBounds() {
        // Default boundary checking, can be overridden
    }
    
    protected void handleCollisions() {
        // Default collision handling, can be overridden
    }
    
    // These methods must be implemented by subclasses
    public abstract void render(ShapeRenderer shapeRenderer);
    
    // Getters and setters
    public Vector2 getPosition() { return position; }
    public float getRotation() { return rotation; }
    public float getRadius() { return radius; }
    public Color getColor() { return color; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public void setRotation(float rotation) { this.rotation = rotation; }
    public void setPosition(float x, float y) { this.position.set(x, y); }
    public void setPosition(Vector2 position) { this.position.set(position); }
}