package com.finpro.frontend.game.entities;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;

public class Bullet extends Entity {
    private Vector2 velocity;
    private float lifetime;
    private float maxLifetime;
    private float damage;
    
    public Bullet(float x, float y, Vector2 direction, float speed, float radius, float damage) {
        super(x, y, radius, Color.BLUE);
        Vector2 normDir = direction.nor();
        this.velocity = new Vector2(normDir.x * speed, normDir.y * speed);
        this.lifetime = 0f;
        this.maxLifetime = 4f; // Bullet disappears after 5 seconds
        this.damage = damage;
    }
    
    @Override
    public void update(float deltaTime) {
        // Move bullet
        position.add(velocity.x * deltaTime, velocity.y * deltaTime);
        
        // Update lifetime
        lifetime += deltaTime;
    }
    
    @Override
    public void render(ShapeRenderer shapeRenderer) {
        shapeRenderer.setColor(color);
        // Draw filled circle by drawing multiple concentric circles
        for (float r = 1; r <= radius; r += 0.5f) {
            shapeRenderer.circle(position.x, position.y, r);
        }
    }
    
    public boolean isExpired() {
        return lifetime >= maxLifetime;
    }
    
    public Vector2 getVelocity() {
        return velocity;
    }

    public float getDamage() {
        return damage;
    }
    
    public void reset(float x, float y, Vector2 direction, float speed, float radius, float damage) {
        this.position.set(x, y);
        Vector2 normDir = direction.nor();
        this.velocity.set(normDir.x * speed, normDir.y * speed);
        this.radius = radius;
        this.lifetime = 0f;
        this.damage = damage;
        this.color = Color.BLUE; // Reset color to default
    }
}