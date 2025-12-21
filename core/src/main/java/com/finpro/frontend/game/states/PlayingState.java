package com.finpro.frontend.game.states;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.finpro.frontend.game.GameWorld;

public class PlayingState implements GameState {
    private GameWorld gameWorld;

    public PlayingState(GameWorld gameWorld) {
        this.gameWorld = gameWorld;
    }

    @Override
    public void enter() {
        System.out.println("Entering Playing State");
    }

    @Override
    public void update(float deltaTime) {
        // Check for PAUSE input
        if (Gdx.input.isKeyJustPressed(Input.Keys.P)) {
            gameWorld.getGameStateController().changeState(GameStateType.PAUSED);
            return;  // Don't update game logic if pausing
        }

        // Update game logic
        gameWorld.updateGameLogic(deltaTime);

        // Check if player is dead
        if (gameWorld.getPlayer().getHealth() <= 0) {
            gameWorld.getGameStateController().changeState(GameStateType.GAME_OVER);
        }
    }

    @Override
    public void render(ShapeRenderer shapeRenderer) {
        gameWorld.renderGameWorld(shapeRenderer);
    }

    @Override
    public void renderText(SpriteBatch batch, BitmapFont font) {
        // No UI text needed during playing state (UI text is handled in Main class)
        // But we still need to pass the font to the UI
        gameWorld.getUI().setFont(font);
        gameWorld.getUI().setSpriteBatch(batch);
    }

    @Override
    public void dispose() {
        //
    }

    @Override
    public void exit() {
        System.out.println("Exiting Playing State");
    }
}
