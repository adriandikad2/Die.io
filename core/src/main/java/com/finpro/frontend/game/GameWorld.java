package com.finpro.frontend.game;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.finpro.frontend.game.entities.Bullet;
import com.finpro.frontend.game.entities.Entity;
import com.finpro.frontend.game.entities.ExplosionEffect;
import com.finpro.frontend.game.entities.PlayerTank;
import com.finpro.frontend.game.entities.Shape;
import com.finpro.frontend.game.entities.Tank;
import com.finpro.frontend.game.entities.VisualEffect;
import com.finpro.frontend.game.physics.CollisionDetector;

import java.util.ArrayList;
import java.util.List;

public class GameWorld {
    private List<Entity> entities;
    private List<Bullet> bullets;
    private List<VisualEffect> visualEffects;
    private PlayerTank player;
    private float worldWidth;
    private float worldHeight;
    
    public GameWorld(float worldWidth, float worldHeight) {
        this.worldWidth = worldWidth;
        this.worldHeight = worldHeight;
        this.entities = new ArrayList<>();
        this.bullets = new ArrayList<>();
        this.visualEffects = new ArrayList<>();
        
        // Create player tank
        this.player = new PlayerTank(worldWidth / 2, worldHeight / 2);
        this.entities.add(player);
        
        // Create some initial shapes
        createInitialShapes();
    }
    
    // Fixed spawn points for shapes in a grid pattern
    private static final float SPAWN_INTERVAL = 200f; // Distance between spawn points
    
    private void createInitialShapes() {
        // Create shapes at random positions (but not too close to player)
        int numShapes = 50; // Total number of shapes to create
        
        for (int i = 0; i < numShapes; i++) {
            // Generate random position
            float x = (float) (Math.random() * worldWidth);
            float y = (float) (Math.random() * worldHeight);
            
            // Skip if too close to player starting position
            float playerX = worldWidth / 2;
            float playerY = worldHeight / 2;
            float distanceToPlayer = (float) Math.sqrt(Math.pow(x - playerX, 2) + Math.pow(y - playerY, 2));
            
            if (distanceToPlayer > 300) { // Don't spawn shapes too close to player
                float radius = (float) (Math.random() * 15 + 10); // Between 10 and 25
                
                // Limit shapes to triangles, squares, pentagons, hexagons, heptagons, and octagons (3-8 sides)
                int sides = (int) (Math.random() * 6) + 3; // Random number between 3 and 8 (inclusive)
                
                // Random color
                float r = (float) (Math.random());
                float g = (float) (Math.random());
                float b = (float) (Math.random());
                
                Shape shape = new Shape(x, y, radius, new com.badlogic.gdx.graphics.Color(r, g, b, 1), sides);
                entities.add(shape);
            } else {
                // If too close to player, try again
                i--;
            }
        }
    }
    
    public void update(float deltaTime) {
        // Update all entities
        for (Entity entity : entities) {
            entity.update(deltaTime);
        }
        
        // Check for collisions between player and shapes
        checkPlayerShapeCollisions();
        
        // Update all bullets
        for (int i = bullets.size() - 1; i >= 0; i--) {
            Bullet bullet = bullets.get(i);
            bullet.update(deltaTime);
            
            // Remove expired bullets
            if (bullet.isExpired()) {
                bullets.remove(i);
                continue;
            }
            
            // Check collision with shapes
            for (int j = entities.size() - 1; j >= 0; j--) {
                Entity entity = entities.get(j);
                
                // Only check collision with shapes (not player or other bullets)
                if (entity instanceof Shape) {
                    Shape shape = (Shape) entity;
                    if (CollisionDetector.checkCollision(bullet, entity)) {
                        // Collision detected
                        shape.takeDamage(bullet.getDamage()); // Bullet damage
                        
                        // Create explosion effect at collision point
                        createExplosionEffect(bullet.getPosition().x, bullet.getPosition().y, 10f, com.badlogic.gdx.graphics.Color.YELLOW);
                        
                        // Remove bullet
                        bullets.remove(i);
                        
                        // Remove shape if destroyed
                        if (shape.isDestroyed()) {
                            // Create bigger explosion when shape is destroyed
                            createExplosionEffect(shape.getPosition().x, shape.getPosition().y, shape.getRadius(), shape.getColor());
                            entities.remove(j);
                            // Give player experience for destroying a shape
                            // Calculate points based on shape size and complexity
                            float points = calculateShapePoints(shape);
                            player.gainExperience(points);
                        }
                        
                        break; // Stop checking other entities for this bullet
                    }
                }
            }
        }
        
        // Update visual effects
        updateVisualEffects(deltaTime);
    }
    
    private void checkPlayerShapeCollisions() {
        // Check collision between player and shapes
        for (int i = 0; i < entities.size(); i++) {
            Entity entity = entities.get(i);
            
            if (entity instanceof Shape && entity != player) {
                Shape shape = (Shape) entity;
                
                if (CollisionDetector.checkCollision(player, entity)) {
                    // Collision with shape - damage player
                    player.setCurrentHealth(player.getHealth() - 5 * shape.getRadius() / 10); // Damage based on shape size
                    
                    // Create collision effect
                    createExplosionEffect(
                        (player.getPosition().x + shape.getPosition().x) / 2,
                        (player.getPosition().y + shape.getPosition().y) / 2,
                        5f,
                        com.badlogic.gdx.graphics.Color.RED
                    );
                    
                    // Push player back to prevent sticking
                    Vector2 pushDir = new Vector2(player.getPosition()).sub(shape.getPosition()).nor();
                    player.setPosition(
                        player.getPosition().x + pushDir.x * 5,
                        player.getPosition().y + pushDir.y * 5
                    );
                }
            }
        }
    }
    
    private float calculateShapePoints(Shape shape) {
        // Calculate points based on shape size and complexity
        float basePoints = shape.getRadius(); // Base points on radius
        float complexityBonus = shape.getSides() * 2; // Bonus for more complex shapes
        
        return basePoints + complexityBonus;
    }
    
    public void updateVisualEffects(float deltaTime) {
        // Update all visual effects
        for (int i = visualEffects.size() - 1; i >= 0; i--) {
            VisualEffect effect = visualEffects.get(i);
            effect.update(deltaTime);
            
            // Remove finished effects
            if (effect.isFinished()) {
                visualEffects.remove(i);
            }
        }
    }
    
    public void render(ShapeRenderer shapeRenderer) {
        // Render all entities
        for (Entity entity : entities) {
            entity.render(shapeRenderer);
        }
        
        // Render all bullets
        for (Bullet bullet : bullets) {
            bullet.render(shapeRenderer);
        }
        
        // Render all visual effects
        for (VisualEffect effect : visualEffects) {
            effect.render(shapeRenderer);
        }
    }
    
    public void handleInput(float mouseX, float mouseY) {
        // Rotate player tank towards mouse
        Vector2 mousePos = new Vector2(mouseX, mouseY);
        Vector2 playerPos = player.getPosition();
        
        float angle = (float) Math.toDegrees(Math.atan2(mousePos.y - playerPos.y, mousePos.x - playerPos.x));
        player.rotate(angle);
        
        // Shooting when mouse is pressed would be handled in the main class
    }
    
    public void shoot() {
        // Check if player's cooldown allows shooting
        if (player.getCurrentCooldown() <= 0) {
            player.shoot();
            // Create bullet based on player's rotation
            createBulletFromPlayer();
        }
    }
    
    private void createBulletFromPlayer() {
        // Get the player's rotation in radians
        float angle = (float) Math.toRadians(player.getRotation());
        
        // Direction vector is in the direction the player is facing
        Vector2 direction = new Vector2((float)Math.cos(angle), (float)Math.sin(angle));
        
        // Create bullets based on player's tank type
        java.util.List<Bullet> newBullets = null;
        
        switch (player.getTankType()) {
            case BASIC:
                // Single bullet
                newBullets = com.finpro.frontend.game.projectile.ProjectilePatterns.createSingleBullet(
                    player, direction, 300f, 3f);
                break;
            case FLANK_GUARD:
                // Spread pattern with 3 bullets
                newBullets = com.finpro.frontend.game.projectile.ProjectilePatterns.createSpreadPattern(
                    player, direction, 300f, 3f, 3);
                break;
            case TRAPPER:
                // Trap pattern
                newBullets = com.finpro.frontend.game.projectile.ProjectilePatterns.createTrapPattern(
                    player, direction, 100f, 5f);
                break;
            case SMASHER:
                // Single powerful bullet
                newBullets = com.finpro.frontend.game.projectile.ProjectilePatterns.createSingleBullet(
                    player, direction, 250f, 5f);
                break;
            case ASSASSIN:
                // Single fast bullet
                newBullets = com.finpro.frontend.game.projectile.ProjectilePatterns.createSingleBullet(
                    player, direction, 400f, 2f);
                break;
            case DESTROYER:
                // Burst pattern with 5 bullets
                newBullets = com.finpro.frontend.game.projectile.ProjectilePatterns.createBurstPattern(
                    player, direction, 300f, 3f, 5);
                break;
            default:
                // Default to single bullet
                newBullets = com.finpro.frontend.game.projectile.ProjectilePatterns.createSingleBullet(
                    player, direction, 300f, 3f);
                break;
        }
        
        // Add all created bullets to the world
        if (newBullets != null) {
            bullets.addAll(newBullets);
        }
    }
    
    public PlayerTank getPlayer() {
        return player;
    }
    
    public List<Entity> getEntities() {
        return entities;
    }
    
    public void addBullet(Bullet bullet) {
        bullets.add(bullet);
    }
    
    public void createExplosionEffect(float x, float y, float radius, com.badlogic.gdx.graphics.Color color) {
        ExplosionEffect explosion = new ExplosionEffect(x, y, radius, color);
        visualEffects.add(explosion);
    }
    
    public float getWorldWidth() { return worldWidth; }
    public float getWorldHeight() { return worldHeight; }
}