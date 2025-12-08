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
import com.finpro.frontend.game.facade.GameFacade;

public class Main extends ApplicationAdapter {
    private ShapeRenderer shapeRenderer;
    private SpriteBatch spriteBatch;  // ← ADD THIS
    private BitmapFont font;  // ← ADD THIS
    private GameFacade gameFacade;
    private OrthographicCamera camera;
    private UI ui;
    private boolean mousePressed;

    @Override
    public void create() {
        shapeRenderer = new ShapeRenderer();
        spriteBatch = new SpriteBatch();  // ← ADD THIS
        font = new BitmapFont();  // ← ADD THIS
        font.getData().setScale(2f);  // ← Make font bigger

        // Initialize the game facade
        gameFacade = new GameFacade();
        gameFacade.initializeGame(2000f, 2000f);

        // Pass font to GameWorld
        gameFacade.getGameWorld().setFont(font);  // ← ADD THIS
        gameFacade.getGameWorld().setSpriteBatch(spriteBatch);  // ← ADD THIS

        // Create UI using the facade
        ui = new UI(gameFacade.getGameWorld().getPlayer());

        // For demo purposes, start as a server
        gameFacade.startServer();

        // Set up camera
        camera = new OrthographicCamera();
        float viewportWidth = 800f;
        float viewportHeight = 600f;
        camera.setToOrtho(false, viewportWidth, viewportHeight);

        mousePressed = false;
    }

    @Override
    public void render() {
        // Handle input
        handleInput();

        // Update game using facade
        float deltaTime = Gdx.graphics.getDeltaTime();
        gameFacade.update(deltaTime);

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

        // Render text (for Game Over state)  ← ADD THIS
        spriteBatch.setProjectionMatrix(camera.combined);
        spriteBatch.begin();
        gameFacade.getGameWorld().renderText();  // ← ADD THIS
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

    // ... rest of the code (handleInput, updateCamera, resize, renderGridBackground) stays the same ...

    @Override
    public void dispose() {
        if (gameFacade != null) {
            gameFacade.cleanup();
        }
        shapeRenderer.dispose();
        spriteBatch.dispose();  // ← ADD THIS
        font.dispose();  // ← ADD THIS
    }

    private void handleInput() {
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

        Vector2 movement = new Vector2(0, 0);
        if (Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.UP)) {
            movement.y += 1;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.S) || Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            movement.y -= 1;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            movement.x -= 1;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            movement.x += 1;
        }

        if (movement.len2() > 0) {
            movement.nor();
        }

        gameFacade.getGameWorld().getPlayer().move(movement, Gdx.graphics.getDeltaTime());
        gameFacade.handleInput(mousePos.x, mousePos.y);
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
