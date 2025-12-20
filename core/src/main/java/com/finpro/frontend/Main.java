package com.finpro.frontend;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.finpro.frontend.game.GameWorld;
import com.finpro.frontend.game.UI;
import com.finpro.frontend.game.commands.*;
import com.finpro.frontend.game.entities.PlayerTank;
import com.finpro.frontend.game.facade.GameFacade;
import com.finpro.frontend.game.input.InputHandler;
import com.finpro.frontend.game.states.GameState;
import com.finpro.frontend.game.states.GameStateType;
import com.finpro.frontend.game.states.GameState;
import com.finpro.frontend.game.states.GameOverState;
import com.finpro.frontend.game.states.PausedState;

public class Main extends ApplicationAdapter {
    private ShapeRenderer shapeRenderer;
    private SpriteBatch spriteBatch;
    private BitmapFont font;
    private GameFacade gameFacade;
    private OrthographicCamera camera;
    private UI ui;
    private boolean mousePressed;

    // Jon - MoveCommand Integration
    private PlayerTank playerTank;
    private InputHandler inputHandler;

    @Override
    public void create() {
        shapeRenderer = new ShapeRenderer();
        spriteBatch = new SpriteBatch();
        font = new BitmapFont();
        font.getData().setScale(2f);

        // Initialize the game facade
        gameFacade = new GameFacade();
        gameFacade.initializeGame(2000f, 2000f);

        // Pass font to GameWorld
        gameFacade.getGameWorld().setFont(font);
        gameFacade.getGameWorld().setSpriteBatch(spriteBatch);

        // Create UI using the facade
        ui = new UI(gameFacade.getGameWorld().getPlayer());

        // Demo h3h3
        gameFacade.startServer();

        // Jon - Input handler untuk command pattern
        inputHandler = new InputHandler();
        playerTank = new PlayerTank(0, 0);

        // Set up camera
        camera = new OrthographicCamera();
        float viewportWidth = 800f;
        float viewportHeight = 600f;
        camera.setToOrtho(false, viewportWidth, viewportHeight);

        mousePressed = false;
    }

    @Override
    public void render() {
        float deltaTime = Gdx.graphics.getDeltaTime();

        // Jon - Updated untuk command pattern
        handleInput();
        inputHandler.handle(deltaTime);

        // Update game using facade
        gameFacade.update(deltaTime);

        // Update UI reference if player changed (after reset)
        if (ui == null || ui.getPlayer() != gameFacade.getGameWorld().getPlayer()) {
            ui = new UI(gameFacade.getGameWorld().getPlayer());
        }

        // Update camera to follow player
        updateCamera();

        // Clear screen
        Gdx.gl.glClearColor(0.95f, 0.95f, 0.95f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // Render game world (shapes)
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        renderGridBackground(shapeRenderer);
        gameFacade.render(shapeRenderer);
        shapeRenderer.end();

        // Render text (for Game Over state)
        spriteBatch.setProjectionMatrix(camera.combined);
        spriteBatch.begin();
        gameFacade.getGameWorld().renderText();
        spriteBatch.end();

        // Render UI
        camera.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        ui.render(shapeRenderer);
        shapeRenderer.end();

        // Switch back to world coordinates
        updateCamera();
    }

    @Override
    public void dispose() {
        if (gameFacade != null) {
            gameFacade.cleanup();
        }
        shapeRenderer.dispose();
        spriteBatch.dispose();
        font.dispose();
    }

    private void handleInput() {
        // CHECK IF GAME IS OVER OR PAUSED - BLOCK INPUT
        GameState currentState = gameFacade.getGameWorld().getGameStateController().getCurrentState();

        if (currentState instanceof GameOverState || currentState instanceof PausedState) {
            // Don't process movement/shooting input during Game Over or Paused
            return;
        }

        // Check if player has an upgrade selection pending
        PlayerTank player = gameFacade.getGameWorld().getPlayer();
        if (player.isUpgradeSelectionPending()) {
            // Handle keyboard input for upgrade selection
            if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1) || Gdx.input.isKeyJustPressed(Input.Keys.Q)) {
                player.selectUpgrade(0); // Health upgrade
            } else if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_2) || Gdx.input.isKeyJustPressed(Input.Keys.W)) {
                player.selectUpgrade(1); // Damage upgrade
            } else if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_3) || Gdx.input.isKeyJustPressed(Input.Keys.E)) {
                player.selectUpgrade(2); // Speed upgrade
            }
            
            // Skip other input handling while upgrade selection is active
            return;
        }

        // Handle mouse input for movement and shooting
        if (Gdx.input.isButtonPressed(Input.Buttons.LEFT)) {
            if (! mousePressed) {
                gameFacade.shoot();
                mousePressed = true;
            }
        } else {
            mousePressed = false;
        }

        Vector3 mousePos = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
        camera.unproject(mousePos);

        // Jon - Updated Movements
        Vector2 movement = new Vector2();
        if (Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.UP)) movement.y += 1;
        if (Gdx.input.isKeyPressed(Input.Keys.S) || Gdx.input.isKeyPressed(Input.Keys.DOWN)) movement.y -= 1;
        if (Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT)) movement.x -= 1;
        if (Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) movement.x += 1;
        if (movement.len2() > 0) {
            movement.nor();
            Command moveCommand = new MoveCommand(gameFacade.getGameWorld().getPlayer(), movement);
            inputHandler.setCommand(moveCommand);
        }

        gameFacade.getGameWorld().getPlayer().move(movement, Gdx.graphics.getDeltaTime());
        gameFacade.handleInput(mousePos.x, mousePos.y);
        
        // Handle mouse click for upgrade selection if an upgrade is pending
        if (Gdx.input.isButtonPressed(Input.Buttons.LEFT)) {
            if (!mousePressed) {
                PlayerTank currentPlayer = gameFacade.getGameWorld().getPlayer();
                if (currentPlayer.isUpgradeSelectionPending()) {
                    // Check which upgrade option was clicked
                    int upgradeOption = ui.getClickedUpgradeOption(Gdx.input.getX(), Gdx.input.getY());
                    if (upgradeOption != -1) {
                        currentPlayer.selectUpgrade(upgradeOption);
                    }
                }
                mousePressed = true;
            }
        } else {
            mousePressed = false;
        }
    }

    private void updateCamera() {
        Vector2 playerPos = gameFacade.getGameWorld().getPlayer().getPosition();
        camera.position.set(playerPos.x, playerPos.y, 0);
        camera.zoom = 0.5f;
        camera.update();
    }

    @Override
    public void resize(int width, int height) {
        float viewportWidth = 800f;
        float viewportHeight = 600f;
        camera.setToOrtho(false, viewportWidth, viewportHeight);
        camera.update();
    }

    private void renderGridBackground(ShapeRenderer shapeRenderer) {
        shapeRenderer.setColor(0.85f, 0.85f, 0.85f, 1f);
        float gridSize = 20f;

        float left = camera.position.x - camera.viewportWidth / 2f;
        float right = camera.position.x + camera.viewportWidth / 2f;
        float top = camera.position.y + camera.viewportHeight / 2f;
        float bottom = camera.position.y - camera.viewportHeight / 2f;

        for (float x = (float) Math.floor(left / gridSize) * gridSize; x <= right; x += gridSize) {
            shapeRenderer.line(x, bottom, x, top);
        }

        for (float y = (float) Math.floor(bottom / gridSize) * gridSize; y <= top; y += gridSize) {
            shapeRenderer.line(left, y, right, y);
        }
    }
}
