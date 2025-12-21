package com.finpro.frontend.game.states;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.finpro.frontend.game.GameWorld;

import java.util.HashMap;
import java.util.Map;

public class GameStateController {
    private Map<GameStateType, GameState> states;
    private GameState currentState;
    private GameWorld gameWorld;

    public GameStateController(GameWorld gameWorld) {
        this.gameWorld = gameWorld;
        this.states = new HashMap<>();

    states.put(GameStateType.MENU, new MenuState(gameWorld));
    states.put(GameStateType.PLAYING, new PlayingState(gameWorld));
        states.put(GameStateType.GAME_OVER, new GameOverState(gameWorld));
        states.put(GameStateType.PAUSED, new PausedState(gameWorld));

    // Start the game in the Menu state so player can enter name / press Play
    currentState = states.get(GameStateType.MENU);
        currentState.enter();
    }

    public void changeState(GameStateType newStateType) {
        if (currentState != null) {
            currentState.exit();
        }

        currentState = states.get(newStateType);

        if (currentState != null) {
            currentState.enter();
        }
    }

    public void update(float deltaTime) {
        if (currentState != null) {
            currentState.update(deltaTime);
        }
    }

    public void render(ShapeRenderer shapeRenderer) {
        if (currentState != null) {
            currentState.render(shapeRenderer);
        }
    }

    public void renderText(SpriteBatch batch, BitmapFont font) {
        if (currentState != null) {
            currentState.renderText(batch, font);
        }
    }

    public GameState getCurrentState() {
        return currentState;
    }
}
