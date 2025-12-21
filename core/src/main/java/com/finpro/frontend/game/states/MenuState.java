package com.finpro.frontend.game.states;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.finpro.frontend.game.GameWorld;

/**
 * Simple Menu state: allows entering a player name (via native text input dialog)
 * and pressing Play. Draws an input box and a Play button.
 */
public class MenuState implements GameState {
    private final GameWorld gameWorld;
    private String playerName = "Player";
    private GlyphLayout layout = new GlyphLayout();
    // In-game text input support
    private InputAdapter inputProcessor;
    private boolean inputFocused = false;
    private StringBuilder nameBuilder = new StringBuilder(playerName);

    public MenuState(GameWorld gameWorld) {
        this.gameWorld = gameWorld;
    }

    @Override
    public void enter() {
        // Initialize with current player name if any
        if (gameWorld != null && gameWorld.getPlayer() != null) {
            if (gameWorld.getPlayer().getName() != null) {
                playerName = gameWorld.getPlayer().getName();
                nameBuilder = new StringBuilder(playerName);
            }
        }

        // Install input processor to capture typed characters while in menu
        inputProcessor = new InputAdapter() {
            @Override
            public boolean keyTyped(char character) {
                if (!inputFocused) return false;
                // Accept printable characters
                if (character == '\b') {
                    if (nameBuilder.length() > 0) nameBuilder.deleteCharAt(nameBuilder.length() - 1);
                } else if (character == '\r' || character == '\n') {
                    // Enter -> start
                    commitNameAndStart();
                } else {
                    // limit length
                    if (nameBuilder.length() < 24 && character >= 32 && character != 127) {
                        nameBuilder.append(character);
                    }
                }
                playerName = nameBuilder.toString();
                return true;
            }

            @Override
            public boolean keyDown(int keycode) {
                if (!inputFocused) return false;
                if (keycode == Input.Keys.BACKSPACE) {
                    if (nameBuilder.length() > 0) nameBuilder.deleteCharAt(nameBuilder.length() - 1);
                    playerName = nameBuilder.toString();
                    return true;
                }
                if (keycode == Input.Keys.ENTER) {
                    commitNameAndStart();
                    return true;
                }
                return false;
            }
        };
        Gdx.input.setInputProcessor(inputProcessor);
    }

    @Override
    public void update(float deltaTime) {
        // Handle mouse click input for the input box and Play button
        if (Gdx.input.isTouched()) {
            float touchX = Gdx.input.getX();
            float touchY = Gdx.graphics.getHeight() - Gdx.input.getY();

            // Calculate button and input box positions (same as render)
            float screenW = Gdx.graphics.getWidth();
            float screenH = Gdx.graphics.getHeight();
            float panelW = Math.min(800f, screenW * 0.7f);
            float panelH = 220f;
            float panelX = (screenW - panelW) / 2f;
            float panelY = (screenH - panelH) / 2f - 40f;

            // Input box
            float inputW = panelW - 120f;
            float inputH = 56f;
            float inputX = panelX + (panelW - inputW) / 2f;
            float inputY = panelY + panelH - 80f;

            // Play button
            float buttonW = Math.min(360f, panelW - 120f);
            float buttonH = 72f;
            float buttonX = panelX + (panelW - buttonW) / 2f;
            float buttonY = panelY + 24f;

            if (touchX >= inputX && touchX <= inputX + inputW && touchY >= inputY && touchY <= inputY + inputH) {
                // Focus the in-game input box so typed keys are captured
                inputFocused = true;
                // ensure current nameBuilder matches playerName
                if (nameBuilder == null) nameBuilder = new StringBuilder(playerName == null ? "" : playerName);
                else {
                    nameBuilder.setLength(0);
                    if (playerName != null) nameBuilder.append(playerName);
                }
            }

            if (touchX >= buttonX && touchX <= buttonX + buttonW && touchY >= buttonY && touchY <= buttonY + buttonH) {
                // Set player name and switch to playing state
                if (gameWorld != null && gameWorld.getPlayer() != null) {
                    gameWorld.getPlayer().setName(playerName);
                }
                gameWorld.getGameStateController().changeState(GameStateType.PLAYING);
            }
        }

        // Also allow pressing Enter to start, or Esc to quit
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            if (gameWorld != null && gameWorld.getPlayer() != null) {
                gameWorld.getPlayer().setName(playerName);
            }
            gameWorld.getGameStateController().changeState(GameStateType.PLAYING);
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            Gdx.app.exit();
        }
    }

    @Override
    public void render(ShapeRenderer shapeRenderer) {
        float screenW = Gdx.graphics.getWidth();
        float screenH = Gdx.graphics.getHeight();

        // Dim background slightly
        shapeRenderer.setColor(0f, 0f, 0f, 0.6f);
        shapeRenderer.rect(0, 0, screenW, screenH);

        // Big title at top center
        // (title is drawn in renderText with SpriteBatch/BitmapFont so here we only reserve space)

        // Centered input panel (transparent rectangle to group controls)
        float panelW = Math.min(800f, screenW * 0.7f);
        float panelH = 220f;
        float panelX = (screenW - panelW) / 2f;
        float panelY = (screenH - panelH) / 2f - 40f; // nudge a bit lower to leave title space

        shapeRenderer.setColor(0.12f, 0.12f, 0.13f, 0.9f);
        shapeRenderer.rect(panelX, panelY, panelW, panelH);

        // Input box (wider, centered inside panel)
        float inputW = panelW - 120f;
        float inputH = 56f;
        float inputX = panelX + (panelW - inputW) / 2f;
        float inputY = panelY + panelH - 80f;

        // Input background
        shapeRenderer.setColor(0.95f, 0.95f, 0.95f, 1f);
        shapeRenderer.rect(inputX, inputY, inputW, inputH);
        // Input border
        shapeRenderer.setColor(0.2f, 0.2f, 0.25f, 1f);
        shapeRenderer.rectLine(inputX, inputY, inputX + inputW, inputY, 2);
        shapeRenderer.rectLine(inputX, inputY + inputH, inputX + inputW, inputY + inputH, 2);
        shapeRenderer.rectLine(inputX, inputY, inputX, inputY + inputH, 2);
        shapeRenderer.rectLine(inputX + inputW, inputY, inputX + inputW, inputY + inputH, 2);

        // Big Play button
        float buttonW = Math.min(360f, panelW - 120f);
        float buttonH = 72f;
        float buttonX = panelX + (panelW - buttonW) / 2f;
        float buttonY = panelY + 24f;

        // Button background (blue-ish)
        shapeRenderer.setColor(0.07f, 0.5f, 0.75f, 1f);
        shapeRenderer.rect(buttonX, buttonY, buttonW, buttonH);

        // Button border
        shapeRenderer.setColor(0.95f, 0.95f, 0.95f, 1f);
        shapeRenderer.rectLine(buttonX, buttonY, buttonX + buttonW, buttonY, 3);
        shapeRenderer.rectLine(buttonX, buttonY + buttonH, buttonX + buttonW, buttonY + buttonH, 3);
        shapeRenderer.rectLine(buttonX, buttonY, buttonX, buttonY + buttonH, 3);
        shapeRenderer.rectLine(buttonX + buttonW, buttonY, buttonX + buttonW, buttonY + buttonH, 3);
    }

    @Override
    public void renderText(SpriteBatch batch, BitmapFont font) {
        float screenW = Gdx.graphics.getWidth();
        float screenH = Gdx.graphics.getHeight();
        float panelW = Math.min(800f, screenW * 0.7f);
        float panelH = 220f;
        float panelX = (screenW - panelW) / 2f;
        float panelY = (screenH - panelH) / 2f - 40f;

        // Big title at top center
        String title = "DIEP.IO";
        font.setColor(Color.WHITE);
        font.getData().setScale(3.2f);
        layout.setText(font, title);
        float titleX = (screenW - layout.width) / 2f;
        float titleY = screenH - 48f; // near top
        font.draw(batch, title, titleX, titleY);

        // Name text inside input
        float inputW = panelW - 120f;
        float inputH = 56f;
        float inputX = panelX + (panelW - inputW) / 2f;
        float inputY = panelY + panelH - 80f;

        font.getData().setScale(1.6f);
        String displayName = playerName == null || playerName.isEmpty() ? "(click to type)" : playerName;
        layout.setText(font, displayName);
        // vertically center text inside input box
        float textY = inputY + (inputH + layout.height) / 2f;
        font.setColor(Color.DARK_GRAY);
        font.draw(batch, displayName, inputX + 18f, textY);

        // Play button label
        float buttonW = Math.min(360f, panelW - 120f);
        float buttonH = 72f;
        float buttonX = panelX + (panelW - buttonW) / 2f;
        float buttonY = panelY + 24f;

        font.getData().setScale(2f);
        String play = "PLAY";
        layout.setText(font, play);
        float playX = buttonX + (buttonW - layout.width) / 2f;
        float playY = buttonY + (buttonH + layout.height) / 2f;
        font.setColor(Color.WHITE);
        font.draw(batch, play, playX, playY);

        // Small instruction
        font.getData().setScale(0.9f);
        String instr = "Press Enter to start";
        layout.setText(font, instr);
        font.setColor(Color.LIGHT_GRAY);
        font.draw(batch, instr, buttonX + (buttonW - layout.width) / 2f, buttonY - 12f);

        // reset scale to 1 to avoid impacting other UI
        font.getData().setScale(1f);
    }

    @Override
    public void exit() {
        // Remove input processor when leaving menu
        inputFocused = false;
        if (inputProcessor != null) {
            Gdx.input.setInputProcessor(null);
            inputProcessor = null;
        }
    }

    @Override
    public void dispose() {
        // Nothing to dispose specifically for menu state currently
        // If we allocated resources here in future, release them now.
        exit();
    }

    // Commit current name to the player and start the game
    private void commitNameAndStart() {
        if (gameWorld != null && gameWorld.getPlayer() != null) {
            String finalName = (playerName == null || playerName.isEmpty()) ? "Player" : playerName;
            gameWorld.getPlayer().setName(finalName);
        }
        // switch to playing
        gameWorld.getGameStateController().changeState(GameStateType.PLAYING);
    }
}
