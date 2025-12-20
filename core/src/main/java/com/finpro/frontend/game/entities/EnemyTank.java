package com.finpro.frontend.game.entities;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector2;

public class EnemyTank extends Tank {
    private EnemyAIState currentState;
    private PlayerTank target;
    private float detectionRange = 300f;
    private float attackRange = 250f;
    private float stateTimer;
    private Vector2 wanderTarget;
    private float worldWidth, worldHeight;

    prublic enum EnemyAIState {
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

        addBarrel(15f, 0,0, 20f, 4f);

        setSpeed(60f);
    }

    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        stateTimer += deltaTime;

        if (target != null) {
            updateAI(deltaTime);
        }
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

    private java.util.Random random = new java.util.Random();

    private void setSpeed(float speed) {
        // This requires Tank class to have a speed setter
        // For now, we can modify Tank. java or use reflection
    }
}
