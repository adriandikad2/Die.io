package com.finpro.frontend.game.managers;

import com.finpro.frontend.game.GameWorld;

/**
 * Singleton pattern implementation for managing game states
 */
public class GameStateManager {
    private static GameStateManager instance;
    private GameWorld currentWorld;
    private GameState currentState;
    
    // Private constructor to prevent instantiation
    private GameStateManager() {
        this.currentState = GameState.MENU;
    }
    
    // Public method to provide access to the singleton instance
    public static GameStateManager getInstance() {
        if (instance == null) {
            instance = new GameStateManager();
        }
        return instance;
    }
    
    public void setWorld(GameWorld world) {
        this.currentWorld = world;
    }
    
    public GameWorld getWorld() {
        return currentWorld;
    }
    
    public void setState(GameState state) {
        this.currentState = state;
    }
    
    public GameState getState() {
        return currentState;
    }
    
    public enum GameState {
        MENU,
        PLAYING,
        PAUSED,
        GAME_OVER
    }
}