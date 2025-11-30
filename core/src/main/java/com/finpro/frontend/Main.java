package com.finpro.frontend;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.finpro.frontend.game.GameWorld;
import com.finpro.frontend.game.UI;
import com.finpro.frontend.game.facade.GameFacade;
import com.finpro.frontend.network.NetworkManager;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends ApplicationAdapter {
    private ShapeRenderer shapeRenderer;
    private GameFacade gameFacade;
    private OrthographicCamera camera;
    private UI ui;
    private boolean mousePressed;
    
    @Override
    public void create() {
        shapeRenderer = new ShapeRenderer();
        
        // Initialize the game facade
        gameFacade = new GameFacade();
        gameFacade.initializeGame(2000f, 2000f);
        
        // Create UI using the facade
        ui = new UI(gameFacade.getGameWorld().getPlayer());
        
        // For demo purposes, start as a server
        gameFacade.startServer();
        
        // Set up camera with a fixed viewport size to prevent zooming out too far
        camera = new OrthographicCamera();
        // Set a fixed viewport size instead of using window dimensions
        float viewportWidth = 800f; // Fixed width
        float viewportHeight = 600f; // Fixed height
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
        
        // Clear screen to light mode
        Gdx.gl.glClearColor(0.95f, 0.95f, 0.95f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        
        // Render game world
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        
        // Render gridded background
        renderGridBackground(shapeRenderer);
        
        gameFacade.render(shapeRenderer);
        
        shapeRenderer.end();
        
        // Render UI (in screen coordinates, not world coordinates)
        // Temporarily switch to screen coordinates for UI
        camera.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        ui.render(shapeRenderer);
        shapeRenderer.end();
        
        // Switch back to world coordinates
        updateCamera(); // This resets the camera to follow the player
    }
    
    private void handleInput() {
        // Handle mouse input for movement and shooting
        if (Gdx.input.isButtonPressed(Input.Buttons.LEFT)) {
            if (!mousePressed) {
                // Mouse was just pressed - shoot
                gameFacade.shoot();
                mousePressed = true;
            }
        } else {
            mousePressed = false;
        }
        
        // Get mouse position in world coordinates
        Vector3 mousePos = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
        camera.unproject(mousePos);
        
        // Handle movement with WASD or arrow keys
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
        
        // Normalize movement vector if needed
        if (movement.len2() > 0) {
            movement.nor();
        }
        
        // Apply movement to player
        // Apply smoother movement to player
        gameFacade.getGameWorld().getPlayer().move(movement, Gdx.graphics.getDeltaTime());
        
        // Handle rotation (tank rotates to follow mouse)
        gameFacade.handleInput(mousePos.x, mousePos.y);
    }
    
    private void updateCamera() {
        // Center camera on player
        Vector2 playerPos = gameFacade.getGameWorld().getPlayer().getPosition();
        camera.position.set(playerPos.x, playerPos.y, 0);
        
        // Set the zoom level to 0.5 for normal-looking view
        camera.zoom = 0.5f;
        
        camera.update();
    }
    
    @Override
    public void resize(int width, int height) {
        // Maintain fixed viewport size to prevent zooming out too far
        float viewportWidth = 800f;
        float viewportHeight = 600f;
        camera.setToOrtho(false, viewportWidth, viewportHeight);
        camera.update();
    }
    
    @Override
    public void dispose() {
        // Cleanup using facade
        if (gameFacade != null) {
            gameFacade.cleanup();
        }
        
        shapeRenderer.dispose();
    }
    
    private void renderGridBackground(ShapeRenderer shapeRenderer) {
        // Set grid color to light gray
        shapeRenderer.setColor(0.85f, 0.85f, 0.85f, 1f);
        
        // Calculate grid spacing based on camera zoom level
        float gridSize = 20f; // 20 pixel grid spacing
        
        // Get camera bounds
        float left = camera.position.x - camera.viewportWidth / 2f;
        float right = camera.position.x + camera.viewportWidth / 2f;
        float top = camera.position.y + camera.viewportHeight / 2f;
        float bottom = camera.position.y - camera.viewportHeight / 2f;
        
        // Draw vertical lines
        for (float x = (float) Math.floor(left / gridSize) * gridSize; x <= right; x += gridSize) {
            shapeRenderer.line(x, bottom, x, top);
        }
        
        // Draw horizontal lines
        for (float y = (float) Math.floor(bottom / gridSize) * gridSize; y <= top; y += gridSize) {
            shapeRenderer.line(left, y, right, y);
        }
    }
}
