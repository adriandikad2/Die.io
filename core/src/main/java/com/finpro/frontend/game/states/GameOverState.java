package com.finpro.frontend.game.states;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.finpro.frontend.game.GameWorld;

public class GameOverState implements GameState {
    private GameWorld gameWorld;
    private float timeInState;
    private float finalScore;
    private int finalLevel;

    public GameOverState(GameWorld gameWorld) {
        this.gameWorld = gameWorld;
    }

    @Override
    public void enter() {
        System.out.println("Entering Game Over State");
        timeInState = 0;

        finalScore = gameWorld.getPlayer().getExperience();
        finalLevel = (int) gameWorld.getPlayer().getLevel();
    }

    @Override
    public void update(float deltaTime) {
        timeInState += deltaTime;

        // Press R to restart
        if (Gdx.input.isKeyJustPressed(Input.Keys.R)) {
            gameWorld.reset();
            gameWorld.getGameStateController().changeState(GameStateType.PLAYING);  // ← RENAME
        }

        // Press ESC to quit
        if (Gdx.input.isKeyJustPressed(Input.Keys. ESCAPE)) {
            Gdx.app.exit();
        }
    }

    @Override
    public void render(ShapeRenderer shapeRenderer) {
        // Render the game world in the background (frozen)
        gameWorld.renderGameWorld(shapeRenderer);

        // Draw semi-transparent overlay
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0, 0, 0, 0.7f);
        shapeRenderer. rect(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        float centerX = Gdx.graphics. getWidth() / 2;
        float centerY = Gdx.graphics.getHeight() / 2;

        // Game Over title
        shapeRenderer.setColor(Color.RED);
        shapeRenderer.rect(centerX - 150, centerY + 70, 300, 60);

        // Stats
        shapeRenderer.setColor(Color.WHITE);
        shapeRenderer.rect(centerX - 125, centerY - 40, 250, 80);

        // Instructions
        shapeRenderer.setColor(Color.YELLOW);
        shapeRenderer.rect(centerX - 100, centerY - 130, 200, 40);

        shapeRenderer.end();
    }

    @Override
    public void exit() {
        System.out.println("Exiting Game Over State");
    }
}
