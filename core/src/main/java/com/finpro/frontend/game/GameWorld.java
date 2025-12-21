package com.finpro.frontend.game;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.finpro.frontend.game.entities.*;
import com.finpro.frontend.game.physics.CollisionDetector;
import com.finpro.frontend.game.states.GameStateController;
import com.finpro.frontend.game.states.GameStateType;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.finpro.frontend.game.pool.ShapePool;
import com.finpro.frontend.game.pool.EnemyPool;

public class GameWorld {
    private float worldWidth;
    private float worldHeight;
    private List<Entity> entities;
    private List<Bullet> bullets;
    private List<VisualEffect> visualEffects;
    private PlayerTank player;
    private Random random;
    private GameStateController gameStateController;
    private BitmapFont font;
    private SpriteBatch spriteBatch;
    private ShapePool shapePool;
    private EnemyPool enemyPool;
    private UI ui;

    public GameWorld(float worldWidth, float worldHeight) {
        this.worldWidth = worldWidth;
        this.worldHeight = worldHeight;
        this.entities = new ArrayList<>();
        this.bullets = new ArrayList<>();
        this.visualEffects = new ArrayList<>();
        this.random = new Random();

        this.player = new PlayerTank(worldWidth / 2, worldHeight / 2);
        this.entities.add(player);

        // Initialize the shape pool with an initial size and max size
        this.shapePool = new ShapePool(20, 25); // Start with 20 shapes, max 25

        // Initialize the enemy pool with an initial size and max size
        this.enemyPool = new EnemyPool(5, 10, worldWidth, worldHeight); // Start with 5 enemies, max 10

        createInitialShapes();

        this.gameStateController = new GameStateController(this);

        // Initialize UI
        this.ui = new UI(player);
    }

    private void createInitialShapes() {
        int numShapes = 25;

        for (int i = 0; i < numShapes; i++) {
            float x = random.nextFloat() * worldWidth;
            float y = random.nextFloat() * worldHeight;

            float playerX = worldWidth / 2;
            float playerY = worldHeight / 2;
            float distanceToPlayer = (float) Math.sqrt(Math.pow(x - playerX, 2) + Math.pow(y - playerY, 2));

            if (distanceToPlayer > 500) {
                float radius = 20 + random.nextFloat() * 30;
                int sides = 3 + random.nextInt(6);

                Color color = new Color(
                    random.nextFloat(),
                    random.nextFloat(),
                    random.nextFloat(),
                    1f
                );

                // Use the shape pool to acquire a shape instead of creating a new one
                Shape shape = shapePool.acquire(x, y, radius, color, sides);
                if (shape != null) {
                    entities.add(shape);
                }
            } else {
                i--;
            }
        }

        // Create initial enemies at corners of the map (away from center where player starts)
        int numEnemies = 10;
        for (int i = 0; i < numEnemies; i++) {
            EnemyTank enemy = null;

            // Place enemies at different positions away from the player
            switch(i % 4) {
                case 0: // Top-left corner
                    enemy = enemyPool.acquire(100, 100);
                    break;
                case 1: // Top-right corner
                    enemy = enemyPool.acquire(worldWidth - 100, 100);
                    break;
                case 2: // Bottom-left corner
                    enemy = enemyPool.acquire(100, worldHeight - 100);
                    break;
                case 3: // Bottom-right corner
                    enemy = enemyPool.acquire(worldWidth - 100, worldHeight - 100);
                    break;
            }

            if (enemy != null) {
                enemy.setTarget(player);
                entities.add(enemy);
            }
        }
    }

    public void update(float deltaTime) {
        // Check if player has a pending upgrade selection - if so, pause game logic updates
        if (player.isUpgradeSelectionPending()) {
            // Handle UI input for upgrade selection
            handleUIInput();
            // Only update the player's state to allow for visual updates during selection
            player.update(deltaTime);
            return;
        }

        gameStateController.update(deltaTime);
    }

    public void handleUIInput() {
        if (ui != null) {
            ui.handleInput();
        }
    }

    public void updateGameLogic(float deltaTime) {
        for (Entity entity :  entities) {
            entity.update(deltaTime);

            if (entity instanceof EnemyTank enemy) {
                if (enemy.getCurrentState() == EnemyTank.EnemyAIState.ATTACKING && enemy.canShoot()) {
                    createBulletFromEntity(enemy);
                    enemy.resetCooldown();
                }
            }
        }

        for (int i = bullets.size() - 1; i >= 0; i--) {
            Bullet bullet = bullets.get(i);
            bullet.update(deltaTime);

            if (bullet.isExpired() ||
                bullet.getPosition().x < 0 || bullet.getPosition().x > worldWidth ||
                bullet.getPosition().y < 0 || bullet.getPosition().y > worldHeight) {
                bullets.remove(i);
                continue;
            }

            for (int j = entities.size() - 1; j >= 0; j--) {
                Entity entity = entities.get(j);

                // Bullet hits shape (SUDAH ADA sebelumnya)
                if (entity instanceof Shape) {
                    Shape shape = (Shape) entity;

                    if (CollisionDetector.checkCollision(bullet, entity)) {
                        shape.takeDamage(bullet.getDamage());  // ← UBAH: Pakai bullet.getDamage()

                        createExplosionEffect(bullet.getPosition().x, bullet.getPosition().y, 10f, Color.BLUE);
                        bullets.remove(i);

                        if (shape.isDestroyed()) {
                            createExplosionEffect(shape.getPosition().x, shape.getPosition().y, shape.getRadius(), shape.getColor());

                            // Instead of removing the shape from entities, return it to the pool
                            entities.remove(j);
                            shapePool.release(shape);

                            // Add a new shape to maintain the population
                            Shape newShape = shapePool.acquireRandom(worldWidth, worldHeight,
                                player.getPosition().x, player.getPosition().y, 300);
                            if (newShape != null) {
                                entities.add(newShape);
                            }

                            float points = calculateShapePoints(shape);
                            player.gainExperience(points);
                            // Also increment score (showed to user)
                            player.addScore((int) points);
                        }

                        break;
                    }
                }

                if (entity instanceof PlayerTank && entity == player) {
                    // Prevent player from being damaged by their own bullets
                    if (bullet.getOwner() == Bullet.BulletOwner.PLAYER) {
                        // ignore friendly bullet
                    } else if (CollisionDetector.checkCollision(bullet, entity)) {
                        player.setCurrentHealth(player.getHealth() - bullet.getDamage());
                        createExplosionEffect(bullet.getPosition().x, bullet.getPosition().y, 8f, Color.RED);
                        bullets.remove(i);
                        break;
                    }
                }

                if (entity instanceof EnemyTank) {
                    // Prevent enemies from being damaged by enemy bullets (friendly fire)
                    if (bullet.getOwner() == Bullet.BulletOwner.ENEMY) {
                        // ignore
                    } else if (CollisionDetector.checkCollision(bullet, entity)) {
                        EnemyTank enemy = (EnemyTank) entity;
                        enemy.setCurrentHealth(enemy.getHealth() - bullet.getDamage());
                        createExplosionEffect(bullet.getPosition().x, bullet.getPosition().y, 8f, Color.ORANGE);
                        bullets.remove(i);

                        // Remove enemy if dead
                        if (enemy.getHealth() <= 0) {
                            createExplosionEffect(enemy.getPosition().x, enemy.getPosition().y, enemy.getRadius() * 2, Color.RED);

                            // Instead of removing the enemy from entities, return it to the pool
                            entities.remove(j);
                            enemyPool.release(enemy);

                            // Check if we can spawn a new enemy based on respawn cooldown
                            if (enemyPool.isRespawnReady()) {
                                // Add a new enemy to maintain the population - spawn at random shape away from player
                                EnemyTank newEnemy = enemyPool.acquireAtRandomShape(getShapes(), player.getPosition().x, player.getPosition().y);
                                if (newEnemy != null) {
                                    newEnemy.setTarget(player);
                                    entities.add(newEnemy);
                                }
                            }

                            player.gainExperience(100); // Reward for killing enemy
                            // Also increment score for enemy kill
                            player.addScore(100);
                        }
                        break;
                    }
                }
            }
        }

        checkPlayerShapeCollisions();
        updateVisualEffects(deltaTime);

        // Update the shape pool
        shapePool.update(deltaTime);

        // Update the enemy pool
        enemyPool.update(deltaTime);

        // Periodically spawn enemies if population is low and cooldown is ready
        // This helps maintain enemy population over time
        if (enemyPool.isRespawnReady() && enemyPool.getActiveCount() < 5) { // Maintain at least 5 enemies
            spawnEnemyIfPossible();
        }
    }

    private void spawnEnemyIfPossible() {
        // Only spawn a new enemy if respawn cooldown is ready and we're below max capacity
        if (enemyPool.isRespawnReady() && enemyPool.getActiveCount() < enemyPool.getTotalCount()) {
            EnemyTank newEnemy = enemyPool.acquireAtRandomShape(getShapes(), player.getPosition().x, player.getPosition().y);
            if (newEnemy != null) {
                newEnemy.setTarget(player);
                entities.add(newEnemy);
            }
        }
    }

    private void checkPlayerShapeCollisions() {
        for (int i = entities.size() - 1; i >= 0; i--) {
            Entity entity = entities.get(i);

            if (entity instanceof Shape && entity != player) {
                Shape shape = (Shape) entity;

                if (CollisionDetector.checkCollision(player, entity)) {
                    player.setCurrentHealth(player.getHealth() - 5 * shape.getRadius() / 10);

                    createExplosionEffect(
                        (player.getPosition().x + shape.getPosition().x) / 2,
                        (player.getPosition().y + shape.getPosition().y) / 2,
                        5f,
                        Color.RED
                    );

                    // Apply damage to the shape based on its size
                    float damage = 5 * shape.getRadius() / 10;
                    shape.takeDamage(damage);

                    // If the shape is destroyed from collision damage
                    if (shape.isDestroyed()) {
                        entities.remove(i);
                        shapePool.release(shape);

                        // Add a new shape to maintain the population
                        Shape newShape = shapePool.acquireRandom(worldWidth, worldHeight,
                            player.getPosition().x, player.getPosition().y, 300);
                        if (newShape != null) {
                            entities.add(newShape);
                        }
                    } else {
                        Vector2 pushDir = new Vector2(player.getPosition()).sub(shape.getPosition()).nor();
                        player.setPosition(
                            player.getPosition().x + pushDir.x * 5,
                            player.getPosition().y + pushDir.y * 5
                        );
                    }
                }
            }
        }
    }

    private void updateVisualEffects(float deltaTime) {
        for (int i = visualEffects.size() - 1; i >= 0; i--) {
            VisualEffect effect = visualEffects.get(i);
            effect.update(deltaTime);

            if (effect.isFinished()) {
                visualEffects.remove(i);
            }
        }
    }

    private float calculateShapePoints(Shape shape) {
        // Calculate points based on shape size and complexity
        float basePoints = shape.getRadius(); // Base points on radius
        float complexityBonus = shape.getSides() * 2; // Bonus for more complex shapes (3-8 sides)

        return basePoints + complexityBonus;
    }

    public void render(ShapeRenderer shapeRenderer) {
        gameStateController.render(shapeRenderer);
    }

    // NEW METHOD
    public void renderText() {
        if (spriteBatch != null && font != null) {
            gameStateController.renderText(spriteBatch, font);
        }
    }

    public void renderGameWorld(ShapeRenderer shapeRenderer) {
        renderGridBackground(shapeRenderer);
        for (Entity entity : entities) {
            entity.render(shapeRenderer);
        }
        for (Bullet bullet : bullets) {
            bullet.render(shapeRenderer);
        }
        for (VisualEffect effect : visualEffects) {
            effect.render(shapeRenderer);
        }
    }

    private void renderGridBackground(ShapeRenderer shapeRenderer) {
        shapeRenderer.setColor(0.9f, 0.9f, 0.9f, 1f);

        float gridSize = 50f;
        float worldWidth = getWorldWidth();
        float worldHeight = getWorldHeight();

        for (float x = 0; x <= worldWidth; x += gridSize) {
            shapeRenderer.rectLine(x, 0, x, worldHeight, 1);
        }

        for (float y = 0; y <= worldHeight; y += gridSize) {
            shapeRenderer.rectLine(0, y, worldWidth, y, 1);
        }
    }

    public void reset() {
        entities.clear();
        bullets.clear();
        visualEffects.clear();

        this.player = new PlayerTank(worldWidth / 2, worldHeight / 2);
        this.entities.add(player);

        // Reset the shape pool as well
        this.shapePool = new ShapePool(50, 200); // Reinitialize the pool

        // Reset the enemy pool as well
        this.enemyPool = new EnemyPool(10, 50, worldWidth, worldHeight); // Reinitialize the pool

        // Reset UI with new player
        this.ui = new UI(player);

        createInitialShapes();
    }

    public void handleInput(float mouseX, float mouseY) {
        Vector2 mousePos = new Vector2(mouseX, mouseY);
        Vector2 playerPos = player.getPosition();

        float angle = (float) Math.toDegrees(Math.atan2(mousePos.y - playerPos.y, mousePos.x - playerPos.x));
        player.rotate(angle);
    }

    public void shoot() {
        // Only shoot if the player tank can shoot (cooldown ready)
        if (player.canShoot()) {
            player.shoot();  // This will reset the cooldown
            createBulletFromPlayer();
        }
    }

    public void createBulletFromEntity(Entity shooter) {
        if (!(shooter instanceof Tank)) return;

        Tank tank = (Tank) shooter;
        float angle = (float) Math.toRadians(tank.getRotation());
        Vector2 direction = new Vector2((float)Math.cos(angle), (float)Math.sin(angle));

        Bullet bullet = new Bullet(
            tank.getPosition().x + direction.x * tank.getRadius(),
            tank.getPosition().y + direction.y * tank.getRadius(),
            direction,
            300f,  // speed
            3f,    // radius
            25f,   // damage
            Bullet.BulletOwner.ENEMY
        );

        bullets.add(bullet);
    }

    private void createBulletFromPlayer() {
        float angle = (float) Math.toRadians(player.getRotation());
        Vector2 direction = new Vector2((float)Math.cos(angle), (float)Math.sin(angle));

        java.util.List<Bullet> newBullets = null;

        switch (player.getTankType()) {
            case BASIC:
                newBullets = com.finpro.frontend.game.projectile.ProjectilePatterns.createSingleBullet(player, direction, 300f, 3f);
                break;
            case FLANK_GUARD:
                newBullets = com.finpro.frontend.game.projectile.ProjectilePatterns.createSpreadPattern(player, direction, 300f, 3f, 3);
                break;
            case TRAPPER:
                newBullets = com.finpro.frontend.game.projectile.ProjectilePatterns.createTrapPattern(player, direction, 100f, 5f);
                break;
            case SMASHER:
                newBullets = com.finpro.frontend.game.projectile.ProjectilePatterns.createSingleBullet(player, direction, 250f, 5f);
                break;
            case ASSASSIN:
                newBullets = com.finpro.frontend.game.projectile.ProjectilePatterns.createSingleBullet(player, direction, 400f, 2f);
                break;
            case DESTROYER:
                newBullets = com.finpro.frontend.game.projectile.ProjectilePatterns.createBurstPattern(player, direction, 300f, 3f, 5);
                break;
            default:
                newBullets = com.finpro.frontend.game.projectile.ProjectilePatterns.createSingleBullet(player, direction, 300f, 3f);
                break;
        }

        if (newBullets != null) {
            // Bullets from ProjectilePatterns already have PLAYER owner by default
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

    public void createExplosionEffect(float x, float y, float radius, Color color) {
        ExplosionEffect explosion = new ExplosionEffect(x, y, radius, color);
        visualEffects.add(explosion);
    }

    public GameStateController getGameStateController() {
        return gameStateController;
    }

    // NEW SETTERS
    public void setFont(BitmapFont font) {
        this.font = font;
        // Forward font to UI immediately so UI.render can use it (upgrade texts)
        if (this.ui != null) {
            this.ui.setFont(font);
        }
    }

    public void setSpriteBatch(SpriteBatch spriteBatch) {
        this.spriteBatch = spriteBatch;
        // Forward sprite batch to UI immediately so UI.render can draw text
        if (this.ui != null) {
            this.ui.setSpriteBatch(spriteBatch);
        }
    }

    public float getWorldWidth() { return worldWidth; }
    public float getWorldHeight() { return worldHeight; }

    public UI getUI() {
        return ui;
    }

    private List<com.finpro.frontend.game.entities.Shape> getShapes() {
        List<com.finpro.frontend.game.entities.Shape> shapes = new ArrayList<>();
        for (Entity entity : entities) {
            if (entity instanceof com.finpro.frontend.game.entities.Shape) {
                shapes.add((com.finpro.frontend.game.entities.Shape) entity);
            }
        }
        return shapes;
    }
}
