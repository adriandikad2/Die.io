package com.finpro.frontend.game.entities;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;

public abstract class Entity {
    protected Vector2 position;
    protected float rotation;
    protected float radius;
    protected Color color;
    
    public Entity(float x, float y, float radius, Color color) {
        this.position = new Vector2(x, y);
        this.rotation = 0;
        this.radius = radius;
        this.color = color;
    }
    
    public abstract void update(float deltaTime);
    public abstract void render(ShapeRenderer shapeRenderer);
    
    // Getters and setters
    public Vector2 getPosition() { return position; }
    public float getRotation() { return rotation; }
    public float getRadius() { return radius; }
    public com.badlogic.gdx.graphics.Color getColor() { return color; }
    public void setRotation(float rotation) { this.rotation = rotation; }
    public void setPosition(float x, float y) { this.position.set(x, y); }
    public void setPosition(Vector2 position) { this.position.set(position); }
}