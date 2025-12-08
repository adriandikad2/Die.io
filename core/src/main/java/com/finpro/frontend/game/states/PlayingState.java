package com.finpro.frontend.game.states;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.finpro.frontend.game.GameWorld;

public class PlayingState implements GameState {
    private GameWorld gameWorld;

    public PlayingState(GameWorld gameWorld) {
        this. gameWorld = gameWorld;
    }

    @Override
    public void enter() {
        System.out.println("Entering Playing State");
    }

    @Override
    public void update(float deltaTime) {
        gameWorld.updateGameLogic(deltaTime);

        // Check if player is dead
        if (gameWorld.getPlayer().getHealth() <= 0) {
            gameWorld.getGameStateController().changeState(GameStateType.GAME_OVER);  // ← RENAME
        }
    }

    @Override
    public void render(ShapeRenderer shapeRenderer) {
        gameWorld. renderGameWorld(shapeRenderer);
    }

    @Override
    public void exit() {
        System.out.println("Exiting Playing State");
    }
}
