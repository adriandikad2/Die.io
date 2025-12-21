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
    private boolean inputFocused = true;
    private StringBuilder nameBuilder = new StringBuilder(playerName);
    private boolean wasTouched = false;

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

        inputFocused = true;

        // Install input processor to capture typed characters while in menu
        inputProcessor = new InputAdapter() {
            @Override
            public boolean keyTyped(char character) {
                if (! inputFocused) return false;

                if (character == '\r' || character == '\n') {
                    commitNameAndStart();
                } else {
                    if (character >= 32 && character != 127) {
                        if (nameBuilder.length() < 24) {
                            nameBuilder.append(character);
                        }
                    }
                }
                playerName = nameBuilder.toString();
                return true;
            }

            @Override
            public boolean keyDown(int keycode) {
                if (! inputFocused) return false;

                // ✅ Handle backspace ONLY here
                if (keycode == Input.Keys.BACKSPACE) {
                    if (nameBuilder.length() > 0) {
                        nameBuilder.deleteCharAt(nameBuilder.length() - 1);
                        playerName = nameBuilder.toString();
                    }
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
        boolean isTouched = Gdx.input.isTouched();

        if (! isTouched && wasTouched) {
            // Mouse/touch was just released (click event)
            float touchX = Gdx.input.getX();
            float touchY = Gdx.graphics.getHeight() - Gdx.input.getY();

            // Calculate button and input box positions (same as render)
            float screenW = Gdx.graphics.getWidth();
            float screenH = Gdx.graphics.getHeight();
            float panelW = Math.min(800f, screenW * 0.7f);
            float panelH = 220f;
            float panelX = (screenW - panelW) / 2f;
            float panelY = (screenH - panelH) / 2f - 40f;

            // Input box bounds
            float inputW = panelW - 120f;
            float inputH = 56f;
            float inputX = panelX + (panelW - inputW) / 2f;
            float inputY = panelY + panelH - 80f;

            // Play button bounds
            float buttonW = Math.min(360f, panelW - 120f);
            float buttonH = 72f;
            float buttonX = panelX + (panelW - buttonW) / 2f;
            float buttonY = panelY + 24f;

            if (touchX >= inputX && touchX <= inputX + inputW &&
                touchY >= inputY && touchY <= inputY + inputH) {
                inputFocused = true;
                System.out.println("Input box focused");
            }

            if (touchX >= buttonX && touchX <= buttonX + buttonW &&
                touchY >= buttonY && touchY <= buttonY + buttonH) {
                System.out.println("Play button clicked!");
                commitNameAndStart();
            }
        }

        wasTouched = isTouched;
    }

    @Override
    public void render(ShapeRenderer shapeRenderer) {
        float screenW = Gdx.graphics.getWidth();
        float screenH = Gdx.graphics.getHeight();

        // Dim background
        shapeRenderer.setColor(0f, 0f, 0f, 0.6f);
        shapeRenderer.rect(0, 0, screenW, screenH);

        // Centered input panel
        float panelW = Math.min(800f, screenW * 0.7f);
        float panelH = 220f;
        float panelX = (screenW - panelW) / 2f;
        float panelY = (screenH - panelH) / 2f - 40f;

        shapeRenderer.setColor(0.12f, 0.12f, 0.13f, 0.9f);
        shapeRenderer.rect(panelX, panelY, panelW, panelH);

        // Input box
        float inputW = panelW - 120f;
        float inputH = 56f;
        float inputX = panelX + (panelW - inputW) / 2f;
        float inputY = panelY + panelH - 80f;

        // Input background (with focus indicator)
        if (inputFocused) {
            shapeRenderer.setColor(1f, 1f, 1f, 1f);  // Bright white when focused
        } else {
            shapeRenderer.setColor(0.95f, 0.95f, 0.95f, 1f);
        }
        shapeRenderer.rect(inputX, inputY, inputW, inputH);

        // Input border (blue when focused)
        if (inputFocused) {
            shapeRenderer.setColor(0.2f, 0.6f, 1f, 1f);  // Blue border
        } else {
            shapeRenderer.setColor(0.2f, 0.2f, 0.25f, 1f);
        }
        shapeRenderer.rectLine(inputX, inputY, inputX + inputW, inputY, 3);
        shapeRenderer.rectLine(inputX, inputY + inputH, inputX + inputW, inputY + inputH, 3);
        shapeRenderer.rectLine(inputX, inputY, inputX, inputY + inputH, 3);
        shapeRenderer.rectLine(inputX + inputW, inputY, inputX + inputW, inputY + inputH, 3);

        // Play button
        float buttonW = Math.min(360f, panelW - 120f);
        float buttonH = 72f;
        float buttonX = panelX + (panelW - buttonW) / 2f;
        float buttonY = panelY + 24f;

        // Hover effect
        float mouseX = Gdx.input.getX();
        float mouseY = Gdx.graphics.getHeight() - Gdx.input.getY();
        boolean isHovering = mouseX >= buttonX && mouseX <= buttonX + buttonW &&
            mouseY >= buttonY && mouseY <= buttonY + buttonH;

        // Button background (brighter on hover)
        if (isHovering) {
            shapeRenderer.setColor(0.1f, 0.6f, 0.85f, 1f);  // Brighter blue on hover
        } else {
            shapeRenderer.setColor(0.07f, 0.5f, 0.75f, 1f);  // Normal blue
        }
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

        // Title
        String title = "DIE.IO";
        font.setColor(Color.WHITE);
        font.getData().setScale(5.5f);
        layout.setText(font, title);
        float titleX = (screenW - layout.width) / 2f;
        float titleY = screenH - 80f;
        font.draw(batch, title, titleX, titleY);

        // Subtitle
        font.getData().setScale(1.8f);
        String subtitle = "Tank Battle Royale";
        layout.setText(font, subtitle);
        font.setColor(Color.LIGHT_GRAY);
        font.draw(batch, subtitle, (screenW - layout.width) / 2f, titleY - 90f);

        // Name text inside input
        float inputW = panelW - 120f;
        float inputH = 56f;
        float inputX = panelX + (panelW - inputW) / 2f;
        float inputY = panelY + panelH - 80f;

        font.getData().setScale(1.6f);
        String displayName = playerName == null || playerName.isEmpty() ? "Enter your name..." : playerName;
        layout.setText(font, displayName);
        float textY = inputY + (inputH + layout.height) / 2f;

        if (playerName == null || playerName.isEmpty()) {
            font.setColor(Color.GRAY);  // Placeholder color
        } else {
            font.setColor(Color.DARK_GRAY);
        }
        font.draw(batch, displayName, inputX + 18f, textY);

        if (inputFocused && ((System.currentTimeMillis() / 500) % 2 == 0)) {
            String cursor = "|";

            if (playerName != null && ! playerName.isEmpty()) {
                layout.setText(font, playerName);  // ← Measure ONLY playerName
            } else {
                layout.width = 0;  // No text = cursor at start
            }

            font.setColor(Color.BLACK);
            float cursorX = inputX + 18f + layout.width;
            font.draw(batch, cursor, cursorX, textY);
        }

        // Play button label
        float buttonW = Math.min(360f, panelW - 120f);
        float buttonH = 72f;
        float buttonX = panelX + (panelW - buttonW) / 2f;
        float buttonY = panelY + 24f;

        font.getData().setScale(2.2f);
        String play = "PLAY GAME";
        layout.setText(font, play);
        float playX = buttonX + (buttonW - layout.width) / 2f;
        float playY = buttonY + (buttonH + layout.height) / 2f;
        font.setColor(Color.WHITE);
        font.draw(batch, play, playX, playY);

        // Instructions
        font.getData().setScale(1f);
        String instr = "Click button or press Enter to start";
        layout.setText(font, instr);
        font.setColor(Color.LIGHT_GRAY);
        font.draw(batch, instr, (screenW - layout.width) / 2f, buttonY - 16f);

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
