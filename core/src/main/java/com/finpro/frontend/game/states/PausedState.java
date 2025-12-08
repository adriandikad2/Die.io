package com.finpro.frontend.game.states;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.finpro.frontend.game.GameWorld;

public class PausedState implements GameState {
    private GameWorld gameWorld;

    public PausedState(GameWorld gameWorld) {
        this.gameWorld = gameWorld;
    }

    @Override
    public void enter() {
        System.out.println("Entering Paused State");
    }

    @Override
    public void update(float deltaTime) {
        // Press P to unpause
        if (Gdx.input.isKeyJustPressed(Input.Keys.P)) {
            gameWorld.getGameStateController().changeState(GameStateType.PLAYING);
        }
    }

    @Override
    public void render(ShapeRenderer shapeRenderer) {
        // Render the game world (frozen)
        gameWorld.renderGameWorld(shapeRenderer);

        // Draw semi-transparent overlay
        shapeRenderer.begin(ShapeRenderer.ShapeType. Filled);
        shapeRenderer.setColor(0, 0, 0, 0.5f);
        shapeRenderer.rect(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        // Draw "PAUSED" text
        float centerX = Gdx.graphics.getWidth() / 2;
        float centerY = Gdx.graphics.getHeight() / 2;
        shapeRenderer.setColor(Color. WHITE);
        shapeRenderer.rect(centerX - 100, centerY - 30, 200, 60);

        shapeRenderer.end();
    }

    @Override
    public void exit() {
        System.out.println("Exiting Paused State");
    }
}
