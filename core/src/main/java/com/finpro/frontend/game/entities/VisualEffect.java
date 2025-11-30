package com.finpro.frontend.game.entities;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;

public abstract class VisualEffect {
    protected Vector2 position;
    protected float lifetime;
    protected float maxLifetime;
    protected boolean active;
    
    public VisualEffect(float x, float y, float maxLifetime) {
        this.position = new Vector2(x, y);
        this.maxLifetime = maxLifetime;
        this.lifetime = maxLifetime;
        this.active = true;
    }
    
    public abstract void update(float deltaTime);
    public abstract void render(ShapeRenderer shapeRenderer);
    
    public boolean isFinished() {
        return !active || lifetime <= 0;
    }
    
    public void finish() {
        active = false;
    }
    
    public Vector2 getPosition() {
        return position;
    }
}