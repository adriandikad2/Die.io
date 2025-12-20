package com.finpro.frontend.game.facade;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.finpro.frontend.game.GameWorld;
import com.finpro.frontend.game.entities.PlayerTank;
import com.finpro.frontend.game.managers.GameStateManager;
import com.finpro.frontend.game.pool.BulletPool;
import com.finpro.frontend.network.NetworkManager;

/**
 * Facade pattern implementation that provides a simplified interface to the complex subsystems
 */
public class GameFacade {
    private GameWorld gameWorld;
    private GameStateManager gameStateManager;
    private BulletPool bulletPool;
    private NetworkManager networkManager;
    private ShapeRenderer shapeRenderer;

    public GameFacade() {
        this.gameStateManager = GameStateManager.getInstance();
        this.networkManager = new NetworkManager();
        this.bulletPool = new BulletPool(10, 100); // Initial size of 10, max of 100
    }

    public void initializeGame(float worldWidth, float worldHeight) {
        this.gameWorld = new GameWorld(worldWidth, worldHeight);
        gameStateManager.setWorld(gameWorld);
        gameStateManager.setState(GameStateManager.GameState.PLAYING);
    }

    public void update(float deltaTime) {
        if (gameStateManager.getState() == GameStateManager.GameState.PLAYING) {
            // Update the game world
            gameWorld.update(deltaTime);

            // Update bullet pool
            bulletPool.update(deltaTime);

            // Send network updates if connected
            if (networkManager.isConnected()) {
                networkManager.sendPlayerUpdate(gameWorld.getPlayer());
            }
        }
    }

    public void render(ShapeRenderer shapeRenderer) {
        if (gameStateManager.getState() == GameStateManager.GameState.PLAYING) {
            // Render game world
            gameWorld.render(shapeRenderer);
        }
    }

    public void handleInput(float mouseX, float mouseY) {
        if (gameStateManager.getState() == GameStateManager.GameState.PLAYING) {
            gameWorld.handleInput(mouseX, mouseY);
        }
    }
    
    public void handleUIInput() {
        if (gameStateManager.getState() == GameStateManager.GameState.PLAYING) {
            // Handle UI input in the game world
            gameWorld.handleUIInput();
        }
    }

    public void move(float moveX, float moveY) {
        if (gameWorld != null && gameWorld.getPlayer() != null) {
            PlayerTank player = gameWorld.getPlayer();
            Vector2 direction = new Vector2(moveX, moveY);

            // Normalize direction if diagonal movement
            if (direction.len() > 0) {
                direction.nor();
            }

            // Move player
            player.move(direction, com.badlogic.gdx.Gdx.graphics.getDeltaTime());
        }
    }

    public void shoot() {
        if (gameStateManager.getState() == GameStateManager.GameState.PLAYING) {
            gameWorld.shoot();
        }
    }

    public void startServer() {
        networkManager.startServer();
    }

    public void connectToServer(String address) {
        networkManager.connectToServer(address);
    }

    public void cleanup() {
        if (networkManager != null) {
            networkManager.disconnect();
        }
    }

    // Getters for accessing subsystems if needed
    public GameWorld getGameWorld() {
        return gameWorld;
    }

    public GameStateManager getGameStateManager() {
        return gameStateManager;
    }

    public NetworkManager getNetworkManager() {
        return networkManager;
    }
}
