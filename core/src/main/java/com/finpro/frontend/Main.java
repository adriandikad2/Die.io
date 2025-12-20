package com.finpro.frontend;

import com.badlogic.gdx.ApplicationAdapter;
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
import com.finpro.frontend.game.facade.GameFacade;
import com.finpro.frontend.game.states.GameOverState;
import com.finpro.frontend.game.states.PausedState;

public class Main extends ApplicationAdapter {
    private ShapeRenderer shapeRenderer;
    private SpriteBatch spriteBatch;
    private BitmapFont font;
    private GameFacade gameFacade;
    private OrthographicCamera camera;
    private UI ui;
    private boolean mousePressed = false;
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

        // Create UI using the facade
        ui = new UI(gameFacade.getGameWorld().getPlayer());
        ui.setFont(font);
        ui.setSpriteBatch(spriteBatch);

        // Demo
        gameFacade.startServer();

        // Set up camera
        camera = new OrthographicCamera();
        float viewportWidth = 800f;
        float viewportHeight = 600f;
        camera.setToOrtho(false, viewportWidth, viewportHeight);
    }

    @Override
    public void render() {
        // Handle input
        handleInput();

        // Update game using facade
        float deltaTime = Gdx.graphics.getDeltaTime();
        gameFacade.update(deltaTime);

        // Update UI reference if player changed (after reset)
        if (ui == null || ui.getPlayer() != gameFacade.getGameWorld().getPlayer()) {
            ui = new UI(gameFacade.getGameWorld().getPlayer());
            ui.setFont(font);
            ui.setSpriteBatch(spriteBatch);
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

        camera.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        spriteBatch.setProjectionMatrix(camera.combined);
        spriteBatch.begin();
        renderVignette();
        spriteBatch.end();

        // Render UI (shapes)
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        ui.render(shapeRenderer);
        shapeRenderer.end();

        // Render UI text (numbers)
        spriteBatch.begin();
        ui.renderText();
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

    private void handleInput() {
        // Check if game is over or paused - block input
        com.finpro.frontend.game.states.GameState currentState =
            gameFacade.getGameWorld().getGameStateController().getCurrentState();

        if (currentState instanceof GameOverState || currentState instanceof PausedState) {
            // Don't process movement/shooting input during Game Over or Paused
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

        // Convert screen coordinates to world coordinates
        Vector2 worldMouse = new Vector2(mouseX, mouseY);
        camera.unproject(new com.badlogic.gdx.math.Vector3(mouseX, Gdx.input.getY(), 0));
        worldMouse.set(camera.position.x + (mouseX - Gdx.graphics.getWidth() / 2),
            camera.position.y + (mouseY - Gdx.graphics.getHeight() / 2));

        gameFacade.handleInput(worldMouse.x, worldMouse.y);

        // Handle WASD movement
        float moveX = 0, moveY = 0;
        if (Gdx.input.isKeyPressed(Input.Keys.W)) moveY += 1;
        if (Gdx.input.isKeyPressed(Input.Keys.S)) moveY -= 1;
        if (Gdx.input.isKeyPressed(Input.Keys.A)) moveX -= 1;
        if (Gdx.input.isKeyPressed(Input.Keys.D)) moveX += 1;

        if (moveX != 0 || moveY != 0) {
            gameFacade.move(moveX, moveY);
        }
    }

    private void updateCamera() {
        com.finpro.frontend.game.entities.PlayerTank player = gameFacade.getGameWorld().getPlayer();
        if (player != null) {
            camera.position.set(player.getPosition().x, player.getPosition().y, 0);
            camera.zoom = 0.5f;
            camera.update();
        }
    }

    @Override
    public void resize(int width, int height) {
        camera.setToOrtho(false, width, height);
    }

    private void renderGridBackground(ShapeRenderer shapeRenderer) {
        shapeRenderer.setColor(0.9f, 0.9f, 0.9f, 1f);

        float gridSize = 50f;
        float worldWidth = gameFacade.getGameWorld().getWorldWidth();
        float worldHeight = gameFacade.getGameWorld().getWorldHeight();

        for (float x = 0; x <= worldWidth; x += gridSize) {
            shapeRenderer.rectLine(x, 0, x, worldHeight, 1);
        }

        for (float y = 0; y <= worldHeight; y += gridSize) {
            shapeRenderer.rectLine(0, y, worldWidth, y, 1);
        }
    }
}
