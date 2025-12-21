package com.finpro.frontend.game.entities;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;

public class EnemyTank extends Tank {
    private EnemyAIState currentState;
    private PlayerTank target;
    private float detectionRange = 300f;
    private float attackRange = 250f;
    private float stateTimer;
    private Vector2 wanderTarget;
    private float worldWidth, worldHeight;
    private java.util.Random random;

    public enum EnemyAIState {
        IDLE,
        WANDERING,
        ATTACKING
    }

    public EnemyTank(float x, float y, float worldWidth, float worldHeight) {
        super(x, y, 15f, Color.RED);
        this.worldWidth = worldWidth;
        this.worldHeight = worldHeight;
        this.currentState = EnemyAIState.IDLE;
        this.stateTimer = 0;
        this.wanderTarget = new Vector2(x, y);
        this.random = new java.util.Random();

        addBarrel(15f, 0,0, 20f, 4f);
        setSpeed(60f);
        setBarrelCooldown(1.5f);
    }

    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        stateTimer += deltaTime;

        if (target != null) {
            updateAI(deltaTime);
        }
    }

    @Override
    public void render(ShapeRenderer shapeRenderer) {
        super.render(shapeRenderer);

        // ===== DRAW HEALTH BAR =====
        float currentHealth = getHealth();
        float maximum = getMaxHealth();
        float healthPercent = currentHealth / maximum;

        float barWidth = getRadius() * 2f;
        float barHeight = 4f;
        float barX = getPosition().x - barWidth / 2;
        float barY = getPosition().y + getRadius() + 10f;

        shapeRenderer.setColor(0.3f, 0.1f, 0.1f, 0.8f);
        shapeRenderer.rect(barX, barY, barWidth, barHeight);

        if (healthPercent > 0.5f) {
            shapeRenderer.setColor(0.2f, 0.8f, 0.2f, 1f);
        } else if (healthPercent > 0.25f) {
            shapeRenderer.setColor(0.9f, 0.9f, 0.2f, 1f);
        } else {
            shapeRenderer.setColor(0.9f, 0.2f, 0.2f, 1f);
        }
        shapeRenderer.rect(barX, barY, barWidth * healthPercent, barHeight);

        shapeRenderer.setColor(1f, 1f, 1f, 1f);
        shapeRenderer.rectLine(barX, barY, barX + barWidth, barY, 1);
        shapeRenderer.rectLine(barX, barY + barHeight, barX + barWidth, barY + barHeight, 1);
        shapeRenderer.rectLine(barX, barY, barX, barY + barHeight, 1);
        shapeRenderer.rectLine(barX + barWidth, barY, barX + barWidth, barY + barHeight, 1);

        // ===== TEST:  DRAW STATE AS RECTANGLE (easier to see) =====
        float stateBoxWidth = 10f;
        float stateBoxHeight = 10f;
        float stateBoxX = getPosition().x - stateBoxWidth / 2;
        float stateBoxY = getPosition().y + getRadius() + 20f;

        // Choose color based on state
        switch (currentState) {
            case IDLE:
                shapeRenderer.setColor(0.7f, 0.7f, 0.7f, 1f); // GRAY
                break;
            case WANDERING:
                shapeRenderer.setColor(0.3f, 0.6f, 1.0f, 1f); // BLUE
                break;
            case ATTACKING:
                shapeRenderer.setColor(1.0f, 0.3f, 0.1f, 1f); // RED-ORANGE
                break;
            default:
                shapeRenderer.setColor(1.0f, 1.0f, 1.0f, 1f); // WHITE
        }

        // Draw filled rectangle
        shapeRenderer.rect(stateBoxX, stateBoxY, stateBoxWidth, stateBoxHeight);

        // White border
        shapeRenderer.setColor(1f, 1f, 1f, 1f);
        shapeRenderer.rectLine(stateBoxX, stateBoxY, stateBoxX + stateBoxWidth, stateBoxY, 1);
        shapeRenderer.rectLine(stateBoxX, stateBoxY + stateBoxHeight, stateBoxX + stateBoxWidth, stateBoxY + stateBoxHeight, 1);
        shapeRenderer.rectLine(stateBoxX, stateBoxY, stateBoxX, stateBoxY + stateBoxHeight, 1);
        shapeRenderer.rectLine(stateBoxX + stateBoxWidth, stateBoxY, stateBoxX + stateBoxWidth, stateBoxY + stateBoxHeight, 1);
    }

    private void drawStateIndicator(ShapeRenderer shapeRenderer) {
        // Draw small colored circle above health bar to indicate state
        float indicatorRadius = 3f;
        float indicatorX = getPosition().x;
        float indicatorY = getPosition().y + getRadius() + 18f;

        Color stateColor;
        switch (currentState) {
            case IDLE:
                stateColor = Color.GRAY;  // Gray for idle
                break;
            case WANDERING:
                stateColor = Color.BLUE;  // Blue for wandering
                break;
            case ATTACKING:
                stateColor = Color.ORANGE;  // Orange for attacking
                break;
            default:
                stateColor = Color.WHITE;
        }

        shapeRenderer.setColor(stateColor);
        shapeRenderer.circle(indicatorX, indicatorY, indicatorRadius);

        // Border
        shapeRenderer.setColor(Color.WHITE);
        shapeRenderer.circle(indicatorX, indicatorY, indicatorRadius, 8);
    }

    private void updateAI(float deltaTime) {
        float distanceToPlayer = getPosition().dst(target.getPosition());

        switch(currentState) {
            case IDLE:
                if (distanceToPlayer < detectionRange) {
                    changeState(EnemyAIState.ATTACKING);
                } else if (stateTimer > 3f) {
                    changeState(EnemyAIState.WANDERING);
                }
                break;

            case WANDERING:
                wander(deltaTime);
                if (distanceToPlayer < detectionRange) {
                    changeState(EnemyAIState.ATTACKING);
                } else if (stateTimer > 5f) {
                    changeState(EnemyAIState.IDLE);
                }
                break;

            case ATTACKING:
                attack(deltaTime);
                if (distanceToPlayer > detectionRange + 50f) {
                    changeState(EnemyAIState.WANDERING);
                }
                break;

        }
    }

    private void changeState(EnemyAIState newState) {
        currentState = newState;
        stateTimer = 0;

        switch (newState) {
            case IDLE:
                System.out.println("Enemies are IDLING");
                break;

            case WANDERING:
                System.out.println("Enemies are WANDERING");

                wanderTarget.set(random.nextFloat() * worldWidth, random.nextFloat() * worldHeight);
                break;

            case ATTACKING:
                System.out.println("Enemies are ATTACKING");
                break;
        }
    }

    private void wander(float deltaTime) {
        Vector2 direction = new Vector2(wanderTarget).sub(getPosition());

        if (direction.len() < 50f) {
            wanderTarget.set(getPosition().x + (random.nextFloat() - 0.5f) * 200f, getPosition().y + (random.nextFloat() - 0.5f) * 200f);
            wanderTarget.x = Math.max(50, Math.min(worldWidth - 50, wanderTarget.x));
            wanderTarget.y = Math.max(50, Math.min(worldHeight - 50, wanderTarget.y));
        }

        direction.nor();
        move(direction, deltaTime);

        float angle = (float) Math.toDegrees(Math.atan2(direction.y, direction.x));
        rotate(angle);
    }

    private void attack(float deltaTime) {
        Vector2 direction = new Vector2(target.getPosition()).sub(getPosition());
        float distance = direction.len();

        float angle = (float) Math.toDegrees(Math.atan2(direction.y, direction.x));
        rotate(angle);

        if (distance > attackRange - 50f) {
            direction.nor();
            move(direction, deltaTime);
        } else if (distance < attackRange - 100f) {
            direction.nor().scl(-1);
            move(direction, deltaTime);
        }
    }

    public void setTarget(PlayerTank target) {
        this.target = target;
    }

    public EnemyAIState getCurrentState() {
        return currentState;
    }
}
