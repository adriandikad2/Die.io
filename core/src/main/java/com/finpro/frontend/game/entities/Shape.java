package com.finpro.frontend.game.entities;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;

public class Shape extends Entity {
    private int sides;
    private float health;
    private float maxHealth;
    
    public Shape(float x, float y, float radius, Color color, int sides) {
        super(x, y, radius, color);
        this.sides = sides;
        this.maxHealth = radius * 10; // Health proportional to size
        this.health = maxHealth;
    }
    
    @Override
    public void update(float deltaTime) {
        // Shapes don't move by default, but can be overridden
    }
    
    @Override
    public void render(ShapeRenderer shapeRenderer) {
        // Draw the shape as solid
        shapeRenderer.setColor(color);
        
        if (sides <= 2) {
            // Circle for circular shapes (0 or 1 sides)
            // Draw filled circle by drawing multiple concentric circles
            for (float r = 1; r <= radius; r += 1) {
                shapeRenderer.circle(position.x, position.y, r);
            }
        } else if (sides >= 3 && sides <= 8) {
            // Draw filled polygon by drawing multiple smaller polygons
            for (float r = 1; r <= radius; r += 1) {
                drawPolygon(shapeRenderer, position.x, position.y, r, sides);
            }
        } else {
            // Default to circle if sides are outside our supported range
            for (float r = 1; r <= radius; r += 1) {
                shapeRenderer.circle(position.x, position.y, r);
            }
        }
        
        // Draw health bar above the shape
        drawHealthBar(shapeRenderer);
    }
    
    private void drawHealthBar(ShapeRenderer shapeRenderer) {
        float healthPercent = health / maxHealth;
        
        // Health bar dimensions
        float barWidth = radius * 1.5f;
        float barHeight = 4f;
        float barX = position.x - barWidth / 2;
        float barY = position.y + radius + 8f; // Position above the shape
        
        // Draw background of health bar
        shapeRenderer.setColor(Color.RED);
        shapeRenderer.rect(barX, barY, barWidth, barHeight);
        
        // Draw health portion
        shapeRenderer.setColor(Color.GREEN);
        shapeRenderer.rect(barX, barY, barWidth * healthPercent, barHeight);
        
        // Draw border
        shapeRenderer.setColor(Color.BLACK);
        shapeRenderer.rectLine(barX, barY, barX + barWidth, barY, 1);
        shapeRenderer.rectLine(barX, barY + barHeight, barX + barWidth, barY + barHeight, 1);
        shapeRenderer.rectLine(barX, barY, barX, barY + barHeight, 1);
        shapeRenderer.rectLine(barX + barWidth, barY, barX + barWidth, barY + barHeight, 1);
    }
    
    private void drawPolygon(ShapeRenderer shapeRenderer, float x, float y, float radius, int sides) {
        float[] vertices = new float[sides * 2];
        
        for (int i = 0; i < sides; i++) {
            float angle = (float) (2 * Math.PI * i / sides);
            vertices[i * 2] = x + (float) Math.cos(angle) * radius;
            vertices[i * 2 + 1] = y + (float) Math.sin(angle) * radius;
        }
        
        // Draw the polygon
        for (int i = 0; i < sides; i++) {
            int next = (i + 1) % sides;
            shapeRenderer.line(vertices[i * 2], vertices[i * 2 + 1], 
                              vertices[next * 2], vertices[next * 2 + 1]);
        }
    }
    
    public void takeDamage(float damage) {
        health -= damage;
        if (health < 0) health = 0;
    }
    
    public boolean isDestroyed() {
        return health <= 0;
    }
    
    public float getHealth() { return health; }
    public float getMaxHealth() { return maxHealth; }
    public int getSides() { return sides; }
    
    public void reset(float x, float y, float radius, Color color, int sides) {
        this.position.set(x, y);
        this.radius = radius;
        this.color = color;
        this.sides = sides;
        this.maxHealth = radius * 10;
        this.health = maxHealth;
    }
}