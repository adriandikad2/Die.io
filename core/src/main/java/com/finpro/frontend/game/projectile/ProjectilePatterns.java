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
        Vector2 pos = shooter.getBarrelEndPosition(); // Get position from barrel end

        bullets.add(new Bullet(pos.x, pos.y, direction, speed, radius, shooter.getBulletDamage(), Bullet.BulletOwner.PLAYER));
        return bullets;
    }

    /**
     * Creates a spread of bullets in multiple directions
     */
    public static List<Bullet> createSpreadPattern(PlayerTank shooter, Vector2 direction, float speed, float radius, int numBullets) {
        List<Bullet> bullets = new ArrayList<>();
        Vector2 pos = shooter.getBarrelEndPosition(); // Get position from barrel end

        float spreadAngle = (float) Math.toRadians(30); // 30 degree spread
        float angleStep = spreadAngle / (numBullets - 1);

        for (int i = 0; i < numBullets; i++) {
            float angleOffset = -spreadAngle / 2 + i * angleStep;
            Vector2 bulletDir = new Vector2(
                (float)(direction.x * Math.cos(angleOffset) - direction.y * Math.sin(angleOffset)),
                (float)(direction.x * Math.sin(angleOffset) + direction.y * Math.cos(angleOffset))
            ).nor();

            bullets.add(new Bullet(pos.x, pos.y, bulletDir, speed, radius, shooter.getBulletDamage(), Bullet.BulletOwner.PLAYER));
        }

        return bullets;
    }

    /**
     * Creates a burst pattern (multiple bullets in quick succession)
     */
    public static List<Bullet> createBurstPattern(PlayerTank shooter, Vector2 direction, float speed, float radius, int numBullets) {
        List<Bullet> bullets = new ArrayList<>();
        Vector2 pos = shooter.getBarrelEndPosition(); // Get position from barrel end

        for (int i = 0; i < numBullets; i++) {
            // All bullets from the same barrel end position
            bullets.add(new Bullet(pos.x, pos. y, direction, speed, radius, shooter.getBulletDamage(), Bullet.BulletOwner.PLAYER));
        }

        return bullets;
    }

    /**
     * Creates trap bullets that stay in place for a while
     */
    public static List<Bullet> createTrapPattern(PlayerTank shooter, Vector2 direction, float speed, float radius) {
        List<Bullet> bullets = new ArrayList<>();
        Vector2 pos = shooter.getBarrelEndPosition(); // Get position from barrel end

        // Create a bullet with special properties (slower speed, larger size)
        Bullet trap = new Bullet(pos.x, pos.y, new Vector2(0, 0), 50f, radius * 1.5f, shooter.getBulletDamage(), Bullet.BulletOwner.PLAYER); // Slow-moving, larger

        bullets.add(trap);
        return bullets;
    }
}
