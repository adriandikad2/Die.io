package com.finpro.frontend.game.states;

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
        gameWorld.updateGameLogic(deltaTime);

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
        // No text needed during playing state
    }

    @Override
    public void exit() {
        System.out.println("Exiting Playing State");
    }
}
