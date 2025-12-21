package com.finpro.frontend.game.entities;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import java.util.ArrayList;
import java.util.List;

public class Tank extends Entity {
    protected float speed;
    protected float health;
    protected float maxHealth;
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
        addToTargetPosition(movement);

        // Smoothly interpolate towards target position
        float lerpFactor = 0.1f; // Smoothing factor
        position.x = position.x + (getTargetPosition().x - position.x) * lerpFactor;
        position.y = position.y + (getTargetPosition().y - position.y) * lerpFactor;
    }

    // Method to set exact position (for collision responses)
    public void setPositionExact(float x, float y) {
        this.position.set(x, y);
        setTargetPosition(x, y);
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
    public void setPosition(float x, float y) {
        super.setPosition(x, y);
        this.targetPosition.set(x, y);
    }

    @Override
    public void render(ShapeRenderer shapeRenderer) {
        // Render tank body
        shapeRenderer.setColor(color);
        shapeRenderer.circle(position.x, position.y, radius);

        // Render all barrels with upgraded design
        for (Barrel barrel :  barrels) {
            float angleRad = (float) Math.toRadians(rotation + barrel.angleOffset);
            float cos = (float) Math.cos(angleRad);
            float sin = (float) Math.sin(angleRad);

            float baseX = position.x + barrel.offsetX * cos - barrel.offsetY * sin;
            float baseY = position.y + barrel.offsetX * sin + barrel.offsetY * cos;
            float tipX = baseX + barrel.length * cos;
            float tipY = baseY + barrel.length * sin;

            // Tapered barrel
            float baseWidth = barrel.width;
            float tipWidth = barrel.width * 0.6f;
            float perpX = -sin;
            float perpY = cos;

            float base1X = baseX + perpX * baseWidth / 2;
            float base1Y = baseY + perpY * baseWidth / 2;
            float base2X = baseX - perpX * baseWidth / 2;
            float base2Y = baseY - perpY * baseWidth / 2;
            float tip1X = tipX + perpX * tipWidth / 2;
            float tip1Y = tipY + perpY * tipWidth / 2;
            float tip2X = tipX - perpX * tipWidth / 2;
            float tip2Y = tipY - perpY * tipWidth / 2;

            // Barrel body
            shapeRenderer.setColor(0.3f, 0.3f, 0.3f, 1f);
            shapeRenderer.triangle(base1X, base1Y, base2X, base2Y, tip1X, tip1Y);
            shapeRenderer.triangle(base2X, base2Y, tip2X, tip2Y, tip1X, tip1Y);

            // Highlight
            shapeRenderer.setColor(0.5f, 0.5f, 0.5f, 1f);
            shapeRenderer.rectLine(base1X, base1Y, tip1X, tip1Y, 1f);

            // Muzzle
            shapeRenderer.setColor(0.15f, 0.15f, 0.15f, 1f);
            shapeRenderer.circle(tipX, tipY, tipWidth * 0.4f);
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
        public float angleOffset;

        Barrel(float offsetX, float offsetY, float rotation, float length, float width) {
            this.offsetX = offsetX;
            this.offsetY = offsetY;
            this.rotation = rotation;
            this.length = length;
            this.width = width;
            this.angleOffset = angleOffset;
        }
    }

    protected void drawHealthBar(ShapeRenderer shapeRenderer) {
        float healthPercent = health / maxHealth;

        float barWidth = radius * 2f;
        float barHeight = 4f;
        float barX = position.x - barWidth / 2;
        float barY = position.y + radius + 10f;

        // Background
        shapeRenderer.setColor(0.3f, 0.1f, 0.1f, 0.8f);
        shapeRenderer.rect(barX, barY, barWidth, barHeight);

        // Health portion
        if (healthPercent > 0.5f) {
            shapeRenderer.setColor(0.2f, 0.8f, 0.2f, 1f);
        } else if (healthPercent > 0.25f) {
            shapeRenderer.setColor(0.9f, 0.9f, 0.2f, 1f);
        } else {
            shapeRenderer.setColor(0.9f, 0.2f, 0.2f, 1f);
        }
        shapeRenderer.rect(barX, barY, barWidth * healthPercent, barHeight);

        // Border
        shapeRenderer.setColor(1f, 1f, 1f, 1f);
        shapeRenderer.rectLine(barX, barY, barX + barWidth, barY, 1);
        shapeRenderer.rectLine(barX, barY + barHeight, barX + barWidth, barY + barHeight, 1);
        shapeRenderer.rectLine(barX, barY, barX, barY + barHeight, 1);
        shapeRenderer.rectLine(barX + barWidth, barY, barX + barWidth, barY + barHeight, 1);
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

    public void setSpeed(float speed) {
        this.speed = speed;
    }

    public float getSpeed() {
        return speed;
    }

    public float getBarrelCooldown() {
        return barrelCooldown;
    }

    public void setBarrelCooldown(float cooldown) {
        this.barrelCooldown = cooldown;
    }

    protected void setRadius(float radius) {
        this.radius = radius;
    }

    // Getters and setters for target position
    protected Vector2 getTargetPosition() {
        return targetPosition;
    }

    protected void setTargetPosition(float x, float y) {
        this.targetPosition.set(x, y);
    }

    protected void addToTargetPosition(Vector2 movement) {
        this.targetPosition.add(movement);
    }
}
