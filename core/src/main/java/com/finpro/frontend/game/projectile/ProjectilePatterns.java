package com.finpro.frontend.game.projectile;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector2;
import com.finpro.frontend.game.entities.Bullet;
import com.finpro.frontend.game.entities.PlayerTank;

import java.util.ArrayList;
import java.util.List;

public class ProjectilePatterns {
    
    public enum PatternType {
        SINGLE,
        SPREAD,
        BURST,
        RING,
        HOMING,
        TRAP
    }
    
    /**
     * Creates a single bullet in the specified direction
     */
    public static List<Bullet> createSingleBullet(PlayerTank shooter, Vector2 direction, float speed, float radius) {
        List<Bullet> bullets = new ArrayList<>();
        Vector2 pos = shooter.getPosition();
        float offset = 30f; // Offset from center of tank
        float bulletX = pos.x + direction.x * offset;
        float bulletY = pos.y + direction.y * offset;
        
        bullets.add(new Bullet(bulletX, bulletY, direction, speed, radius));
        return bullets;
    }
    
    /**
     * Creates a spread of bullets in multiple directions
     */
    public static List<Bullet> createSpreadPattern(PlayerTank shooter, Vector2 direction, float speed, float radius, int numBullets) {
        List<Bullet> bullets = new ArrayList<>();
        Vector2 pos = shooter.getPosition();
        float offset = 30f;
        
        float spreadAngle = (float) Math.toRadians(30); // 30 degree spread
        float angleStep = spreadAngle / (numBullets - 1);
        
        for (int i = 0; i < numBullets; i++) {
            float angleOffset = -spreadAngle / 2 + i * angleStep;
            Vector2 bulletDir = new Vector2(
                (float)(direction.x * Math.cos(angleOffset) - direction.y * Math.sin(angleOffset)),
                (float)(direction.x * Math.sin(angleOffset) + direction.y * Math.cos(angleOffset))
            ).nor();
            
            float bulletX = pos.x + bulletDir.x * offset;
            float bulletY = pos.y + bulletDir.y * offset;
            
            bullets.add(new Bullet(bulletX, bulletY, bulletDir, speed, radius));
        }
        
        return bullets;
    }
    
    /**
     * Creates a burst of bullets in a circular pattern
     */
    public static List<Bullet> createRingPattern(PlayerTank shooter, float speed, float radius, int numBullets) {
        List<Bullet> bullets = new ArrayList<>();
        Vector2 pos = shooter.getPosition();
        float offset = 30f;
        
        float angleStep = (float) (2 * Math.PI / numBullets);
        
        for (int i = 0; i < numBullets; i++) {
            float angle = i * angleStep;
            Vector2 direction = new Vector2((float)Math.cos(angle), (float)Math.sin(angle));
            
            float bulletX = pos.x + direction.x * offset;
            float bulletY = pos.y + direction.y * offset;
            
            bullets.add(new Bullet(bulletX, bulletY, direction, speed, radius));
        }
        
        return bullets;
    }
    
    /**
     * Creates a burst pattern (multiple bullets in quick succession)
     */
    public static List<Bullet> createBurstPattern(PlayerTank shooter, Vector2 direction, float speed, float radius, int numBullets) {
        List<Bullet> bullets = new ArrayList<>();
        Vector2 pos = shooter.getPosition();
        float offset = 30f;
        
        for (int i = 0; i < numBullets; i++) {
            // Slightly different positions for visual effect
            float bulletX = pos.x + direction.x * offset;
            float bulletY = pos.y + direction.y * offset;
            
            // Same direction but different timing effect would be handled by the game system
            bullets.add(new Bullet(bulletX, bulletY, direction, speed, radius));
        }
        
        return bullets;
    }
    
    /**
     * Creates trap bullets that stay in place for a while
     */
    public static List<Bullet> createTrapPattern(PlayerTank shooter, Vector2 direction, float speed, float radius) {
        List<Bullet> bullets = new ArrayList<>();
        Vector2 pos = shooter.getPosition();
        float offset = 30f;
        
        // Calculate where to place the trap
        float bulletX = pos.x + direction.x * offset * 2; // Place further away
        float bulletY = pos.y + direction.y * offset * 2;
        
        // Create a bullet with special properties (slower speed, longer lifetime)
        Bullet trap = new Bullet(bulletX, bulletY, new Vector2(0, 0), 50f, radius * 1.5f); // Slow-moving, larger
        
        bullets.add(trap);
        return bullets;
    }
}