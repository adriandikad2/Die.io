package com.finpro.frontend.game.entities;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;

public class ExplosionEffect extends VisualEffect {
    private float radius;
    private float maxRadius;
    private Color color;
    
    public ExplosionEffect(float x, float y, float maxRadius, Color color) {
        super(x, y, 0.5f); // Lasts for 0.5 seconds
        this.maxRadius = maxRadius;
        this.radius = 0;
        this.color = color;
    }
    
    @Override
    public void update(float deltaTime) {
        if (!active) return;
        
        lifetime -= deltaTime;
        
        // Expand the explosion over time
        float expansionRate = maxRadius / maxLifetime;
        radius += expansionRate * deltaTime;
        
        if (lifetime <= 0) {
            active = false;
        }
    }
    
    @Override
    public void render(ShapeRenderer shapeRenderer) {
        if (!active) return;
        
        // Calculate alpha based on remaining lifetime for fade effect
        float alpha = lifetime / maxLifetime;
        Color colorWithAlpha = new Color(color.r, color.g, color.b, alpha);
        
        shapeRenderer.setColor(colorWithAlpha);
        shapeRenderer.circle(position.x, position.y, radius);
    }
}