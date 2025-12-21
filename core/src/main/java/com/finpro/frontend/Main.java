package com.finpro.frontend;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.finpro.frontend.game.GameWorld;
import com.finpro.frontend.game.UI;
import com.finpro.frontend.game.commands.*;
import com.finpro.frontend.game.entities.PlayerTank;
import com.finpro.frontend.game.facade.GameFacade;
import com.finpro.frontend.game.input.InputHandler;
import com.finpro.frontend.game.states.GameOverState;
import com.finpro.frontend.game.states.PausedState;
import com.finpro.frontend.game.states.PlayingState;
import com.finpro.frontend.game.states.GameState;

public class Main extends Game {
    private ShapeRenderer shapeRenderer;
    private SpriteBatch spriteBatch;
    private BitmapFont font;
    private GameFacade gameFacade;
    private OrthographicCamera camera;
    private boolean mousePressed = false;

    // Jon - MoveCommand Integration
    private PlayerTank playerTank;
    private InputHandler inputHandler;

    private GameState currentState;

    private Texture vignetteTexture;

    @Override
    public void create() {
        shapeRenderer = new ShapeRenderer();
        spriteBatch = new SpriteBatch();
        font = new BitmapFont();
        font.getData().setScale(2f);

        vignetteTexture = new Texture(Gdx.files.internal("Vignette.png"));

        // Initialize the game facade
        gameFacade = new GameFacade();
        gameFacade.initializeGame(2000f, 2000f);

        // Pass font to GameWorld
        gameFacade.getGameWorld().setFont(font);
        gameFacade.getGameWorld().setSpriteBatch(spriteBatch);

        // Set UI font and sprite batch in GameWorld
        gameFacade.getGameWorld().setFont(font);
        gameFacade.getGameWorld().setSpriteBatch(spriteBatch);

        // Demo
        gameFacade.startServer();

        // Jon - Input handler untuk command pattern
        inputHandler = new InputHandler();
        playerTank = gameFacade.getGameWorld().getPlayer();

        // Set up camera
        camera = new OrthographicCamera();
        float viewportWidth = 800f;
        float viewportHeight = 600f;
        camera.setToOrtho(false, viewportWidth, viewportHeight);
    }

    @Override
    public void render() {
        float deltaTime = Gdx.graphics.getDeltaTime();

        if (playerTank != gameFacade.getGameWorld().getPlayer()) {
            playerTank = gameFacade. getGameWorld().getPlayer();
        }

        // Handle input
        handleInput(deltaTime);

        // Handle UI input
        gameFacade.handleUIInput();

        // Update game using facade
        gameFacade.update(deltaTime);

        // No need to update UI reference since it's handled in GameWorld

        // Update camera to follow player
        updateCamera();

        // Clear screen
        Gdx.gl.glClearColor(0.95f, 0.95f, 0.95f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // Render game world (shapes)
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        gameFacade.render(shapeRenderer);
        shapeRenderer.end();

        // Render text (for Game Over state)
        spriteBatch.setProjectionMatrix(camera.combined);
        spriteBatch.begin();
        gameFacade.getGameWorld().renderText();
        spriteBatch.end();

    // Render vignette and UI using a dedicated screen-space projection so overlay coordinates
    // match input coordinates and appear centered regardless of world camera.
    float screenWidth = Gdx.graphics.getWidth();
    float screenHeight = Gdx.graphics.getHeight();
    com.badlogic.gdx.math.Matrix4 screenProjection = new com.badlogic.gdx.math.Matrix4();
    screenProjection.setToOrtho2D(0, 0, screenWidth, screenHeight);

    // Vignette (sprite batch) in screen space
    spriteBatch.setProjectionMatrix(screenProjection);
    spriteBatch.begin();
    renderVignette();
    spriteBatch.end();

    // UI shapes in screen space
    shapeRenderer.setProjectionMatrix(screenProjection);
    shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
    gameFacade.getGameWorld().getUI().render(shapeRenderer);
    shapeRenderer.end();

    // UI text in screen space
    spriteBatch.setProjectionMatrix(screenProjection);
    spriteBatch.begin();
    // Ensure UI has font and batch set (GameWorld.setFont forwards these too)
    gameFacade.getGameWorld().getUI().setFont(font);
    gameFacade.getGameWorld().getUI().setSpriteBatch(spriteBatch);
    gameFacade.getGameWorld().getUI().renderText();
    spriteBatch.end();

        // Switch back to world coordinates
        updateCamera();
    }

    private void renderVignette() {
        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();

        com.badlogic.gdx.math.Matrix4 oldProjection = spriteBatch.getProjectionMatrix().cpy();

        com.badlogic.gdx.math.Matrix4 screenProjection = new com.badlogic.gdx.math.Matrix4();
        screenProjection.setToOrtho2D(0, 0, screenWidth, screenHeight);
        spriteBatch.setProjectionMatrix(screenProjection);

        // Enable proper blending
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        // Set vignette opacity (adjust:  0.3 = light, 0.5 = medium, 0.7 = dark)
        float vignetteOpacity = 0.5f;
        spriteBatch.setColor(1f, 1f, 1f, vignetteOpacity);

        // Draw vignette texture FULL SCREEN
        spriteBatch.draw(vignetteTexture, 0, 0, screenWidth, screenHeight);

        // Reset color
        spriteBatch.setColor(1f, 1f, 1f, 1f);
        spriteBatch.setProjectionMatrix(oldProjection);
    }

    @Override
    public void dispose() {
        if (gameFacade != null) {
            gameFacade.cleanup();
        }
        shapeRenderer.dispose();
        spriteBatch.dispose();
        font.dispose();

        if (vignetteTexture != null) {
            vignetteTexture.dispose();
        }
    }

    private void handleInput(float deltaTime) {
        // If upgrade selection UI is pending, only process UI input - block gameplay input
        if (gameFacade.getGameWorld() != null && gameFacade.getGameWorld().getPlayer() != null
                && gameFacade.getGameWorld().getPlayer().isUpgradeSelectionPending()) {
            // Don't process movement/shooting while upgrade selection is active
            return;
        }
        // Check if game is over or paused - block input
        com.finpro.frontend.game.states.GameState currentState =
            gameFacade.getGameWorld().getGameStateController().getCurrentState();

        if (!(currentState instanceof PlayingState)) {
            // Not in playing state (menu, paused, game over) -> don't process gameplay input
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

        // Handle mouse position for aiming
        float mouseX = Gdx.input.getX();
        float mouseY = Gdx.graphics.getHeight() - Gdx.input.getY();

        // Convert screen coordinates to world coordinates using the camera
        com.badlogic.gdx.math.Vector3 mousePos = new com.badlogic.gdx.math.Vector3(mouseX, Gdx.input.getY(), 0);
        camera.unproject(mousePos);
        Vector2 worldMouse = new Vector2(mousePos.x, mousePos.y);

        gameFacade.handleInput(worldMouse.x, worldMouse.y);

        // Jon - Updated Movements
        Vector2 movement = new Vector2();
        if (Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.UP)) movement.y += 1;
        if (Gdx.input.isKeyPressed(Input.Keys.S) || Gdx.input.isKeyPressed(Input.Keys.DOWN)) movement.y -= 1;
        if (Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT)) movement.x -= 1;
        if (Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) movement.x += 1;
        if (movement.len2() > 0) {
            movement.nor();
        }

        playerTank.move(movement, deltaTime);
    }

    private void updateCamera() {
        if (playerTank != null) {
            camera.position.set(playerTank.getPosition().x, playerTank.getPosition().y, 0);
            camera.zoom = 0.5f;
            camera.update();
        }
    }

    @Override
    public void resize(int width, int height) {
        camera.setToOrtho(false, width, height);
    }
}
