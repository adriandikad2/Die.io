package com.finpro.frontend.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.finpro.frontend.game.entities.PlayerTank;

public class UI {
    private PlayerTank player;
    private BitmapFont font;
    private SpriteBatch spriteBatch;
    // Positions for upgrade labels (calculated during ShapeRenderer pass, drawn during SpriteBatch pass)
    private float upgradeTitleX, upgradeTitleY;
    private float upgradeLabel1X, upgradeLabel1Y;
    private float upgradeLabel2X, upgradeLabel2Y;
    private float upgradeLabel3X, upgradeLabel3Y;

    public UI(PlayerTank player) {
        this.player = player;
    }

    public void setFont(BitmapFont font) {
        this.font = font;
    }

    public void setSpriteBatch(SpriteBatch spriteBatch) {
        this.spriteBatch = spriteBatch;
    }

    public void render(ShapeRenderer shapeRenderer) {
        // Render health bar
        renderHealthBar(shapeRenderer);

        // Render level indicator box
        renderLevelBox(shapeRenderer);

        // Render experience bar
        renderExperienceBar(shapeRenderer);
        
        // Render upgrade selection if pending
        if (player.isUpgradeSelectionPending()) {
            renderUpgradeSelection(shapeRenderer);
        }
    }

    public void renderText() {
        if (font == null || spriteBatch == null) return;

        // Render health text
        renderHealthText();

        // Render level text
        renderLevelText();

        // Render experience text
        renderExperienceText();
        
        // Render upgrade selection text if pending (labels drawn here using sprite batch)
        if (player.isUpgradeSelectionPending()) {
            font.setColor(Color.WHITE);
            font.getData().setScale(1.4f);
            // Title
            font.draw(spriteBatch, "SELECT AN UPGRADE", upgradeTitleX, upgradeTitleY);

            // Option labels (slightly smaller)
            font.getData().setScale(1.0f);
            font.draw(spriteBatch, "Health Upgrade", upgradeLabel1X, upgradeLabel1Y);
            font.draw(spriteBatch, "Damage Upgrade", upgradeLabel2X, upgradeLabel2Y);
            font.draw(spriteBatch, "Speed Upgrade", upgradeLabel3X, upgradeLabel3Y);
        }
    }
    
    private void renderUpgradeSelection(ShapeRenderer shapeRenderer) {
        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();
        
        // Draw a semi-transparent overlay
        shapeRenderer.setColor(new Color(0, 0, 0, 0.7f));
        shapeRenderer.rect(0, 0, screenWidth, screenHeight);
        
    // Draw title background (text will be drawn in sprite batch pass)
    shapeRenderer.setColor(Color.WHITE);
    // store title position for sprite batch pass
    upgradeTitleX = screenWidth/2 - 80;
    upgradeTitleY = screenHeight/2 + 100;
        
        // Draw upgrade options
        float optionWidth = 200;
        float optionHeight = 50;
        float spacing = 20;
        float startX = screenWidth/2 - optionWidth/2;
        float startY = screenHeight/2 + 20;
        
        // Option 1: Health
        shapeRenderer.setColor(Color.RED);
        shapeRenderer.rect(startX, startY - optionHeight, optionWidth, optionHeight);
        shapeRenderer.setColor(Color.WHITE);
        shapeRenderer.rectLine(startX, startY - optionHeight, startX + optionWidth, startY - optionHeight, 2);
        shapeRenderer.rectLine(startX, startY, startX + optionWidth, startY, 2);
        shapeRenderer.rectLine(startX, startY - optionHeight, startX, startY, 2);
        shapeRenderer.rectLine(startX + optionWidth, startY - optionHeight, startX + optionWidth, startY, 2);
    // Store label position for Health option (draw later in spriteBatch pass)
    upgradeLabel1X = startX + 10;
    upgradeLabel1Y = startY - 20;
        
        // Option 2: Damage
        shapeRenderer.setColor(Color.YELLOW);
        shapeRenderer.rect(startX, startY - 2*optionHeight - spacing, optionWidth, optionHeight);
        shapeRenderer.setColor(Color.WHITE);
        shapeRenderer.rectLine(startX, startY - 2*optionHeight - spacing, startX + optionWidth, startY - 2*optionHeight - spacing, 2);
        shapeRenderer.rectLine(startX, startY - optionHeight - spacing, startX + optionWidth, startY - optionHeight - spacing, 2);
        shapeRenderer.rectLine(startX, startY - 2*optionHeight - spacing, startX, startY - optionHeight - spacing, 2);
        shapeRenderer.rectLine(startX + optionWidth, startY - 2*optionHeight - spacing, startX + optionWidth, startY - optionHeight - spacing, 2);
    // Store label position for Damage option
    upgradeLabel2X = startX + 10;
    upgradeLabel2Y = startY - optionHeight - spacing - 20;
        
        // Option 3: Speed
        shapeRenderer.setColor(Color.BLUE);
        shapeRenderer.rect(startX, startY - 3*optionHeight - 2*spacing, optionWidth, optionHeight);
        shapeRenderer.setColor(Color.WHITE);
        shapeRenderer.rectLine(startX, startY - 3*optionHeight - 2*spacing, startX + optionWidth, startY - 3*optionHeight - 2*spacing, 2);
        shapeRenderer.rectLine(startX, startY - 2*optionHeight - 2*spacing, startX + optionWidth, startY - 2*optionHeight - 2*spacing, 2);
        shapeRenderer.rectLine(startX, startY - 3*optionHeight - 2*spacing, startX, startY - 2*optionHeight - 2*spacing, 2);
        shapeRenderer.rectLine(startX + optionWidth, startY - 3*optionHeight - 2*spacing, startX + optionWidth, startY - 2*optionHeight - 2*spacing, 2);
        // Store label position for Speed option
        upgradeLabel3X = startX + 10;
        upgradeLabel3Y = startY - 2*optionHeight - 2*spacing - 20;
    }
    
    // Helper method kept for compatibility; actual text drawing for upgrade UI
    // is performed in renderText() to avoid mixing ShapeRenderer.begin() and
    // SpriteBatch.begin() calls.
    private void drawText(ShapeRenderer shapeRenderer, String text, float x, float y) {
        // Intentionally left blank. Use font + spriteBatch in renderText().
    }
    

    private void renderHealthBar(ShapeRenderer shapeRenderer) {
        float barWidth = 200;
        float barHeight = 20;
        float x = 10;
        float y = 30;

        // Background
        shapeRenderer.setColor(0.2f, 0.2f, 0.2f, 0.9f);
        shapeRenderer.rect(x, y, barWidth, barHeight);

        // Health fill
        float healthPercent = player.getHealth() / player.getMaxHealth();
        shapeRenderer.setColor(0.8f, 0.2f, 0.2f, 1f);  // Red
        shapeRenderer.rect(x, y, barWidth * healthPercent, barHeight);

        // Border
        shapeRenderer.setColor(1f, 1f, 1f, 1f);
        shapeRenderer.rectLine(x, y, x + barWidth, y, 2);
        shapeRenderer.rectLine(x, y + barHeight, x + barWidth, y + barHeight, 2);
        shapeRenderer.rectLine(x, y, x, y + barHeight, 2);
        shapeRenderer.rectLine(x + barWidth, y, x + barWidth, y + barHeight, 2);
    }

    private void renderHealthText() {
        float x = 10;
        float y = 30;
        float barHeight = 20;

        int currentHealth = (int) player.getHealth();
        int maxHealth = (int) player.getMaxHealth();
        String healthText = currentHealth + " / " + maxHealth;

        font.setColor(Color.WHITE);
        font.getData().setScale(1.2f);

        // Center text in health bar
        com.badlogic.gdx.graphics.g2d.GlyphLayout layout = new com.badlogic.gdx.graphics.g2d.GlyphLayout();
        layout.setText(font, healthText);
        float textX = x + (200 - layout.width) / 2;
        float textY = y + barHeight / 2 + layout.height / 2;

        font.draw(spriteBatch, healthText, textX, textY);
    }

    private void renderLevelBox(ShapeRenderer shapeRenderer) {
        float boxSize = 40;
        float x = 10;
        float y = 60;

        // Level box background
        shapeRenderer.setColor(0.1f, 0.1f, 0.3f, 0.9f);
        shapeRenderer.rect(x, y, boxSize, boxSize);

        // Border
        shapeRenderer.setColor(0.3f, 0.7f, 1f, 1f);  // Cyan
        shapeRenderer.rectLine(x, y, x + boxSize, y, 2);
        shapeRenderer.rectLine(x, y + boxSize, x + boxSize, y + boxSize, 2);
        shapeRenderer.rectLine(x, y, x, y + boxSize, 2);
        shapeRenderer.rectLine(x + boxSize, y, x + boxSize, y + boxSize, 2);
    }

    private void renderLevelText() {
        float boxSize = 40;
        float x = 10;
        float y = 60;

        int level = (int) player.getLevel();
        String levelText = String.valueOf(level);

        font.setColor(Color.CYAN);
        font.getData().setScale(2f);  // Big number

        com.badlogic.gdx.graphics.g2d.GlyphLayout layout = new com.badlogic.gdx.graphics.g2d.GlyphLayout();
        layout.setText(font, levelText);
        float textX = x + (boxSize - layout.width) / 2;
        float textY = y + boxSize / 2 + layout.height / 2;

        font.draw(spriteBatch, levelText, textX, textY);
    }

    private void renderExperienceBar(ShapeRenderer shapeRenderer) {
        float barWidth = 160;
        float barHeight = 20;
        float x = 60;  // Next to level box
        float y = 60;

        // Background
        shapeRenderer.setColor(0.2f, 0.2f, 0.2f, 0.9f);
        shapeRenderer.rect(x, y, barWidth, barHeight);

        // Experience fill
        float currentExp = player.getExperience();
        float expToNext = player.getExperienceToNextLevel();
        float expPercent = currentExp / expToNext;
        if (expPercent > 1) expPercent = 1;

        // Gradient effect
        shapeRenderer.setColor(0.9f, 0.8f, 0.1f, 1f);  // Gold
        shapeRenderer.rect(x, y, barWidth * expPercent, barHeight);

        // Border
        shapeRenderer.setColor(1f, 1f, 1f, 1f);
        shapeRenderer.rectLine(x, y, x + barWidth, y, 2);
        shapeRenderer.rectLine(x, y + barHeight, x + barWidth, y + barHeight, 2);
        shapeRenderer.rectLine(x, y, x, y + barHeight, 2);
        shapeRenderer.rectLine(x + barWidth, y, x + barWidth, y + barHeight, 2);
    }

    private void renderExperienceText() {
        float barWidth = 160;
        float barHeight = 20;
        float x = 60;
        float y = 60;

        int currentExp = (int) player.getExperience();
        int expToNext = (int) player.getExperienceToNextLevel();
        String expText = currentExp + " / " + expToNext;

        font.setColor(Color.WHITE);
        font.getData().setScale(1.0f);

        com.badlogic.gdx.graphics.g2d.GlyphLayout layout = new com.badlogic.gdx.graphics.g2d.GlyphLayout();
        layout.setText(font, expText);
        float textX = x + (barWidth - layout.width) / 2;
        float textY = y + barHeight / 2 + layout.height / 2;

        font.draw(spriteBatch, expText, textX, textY);
    }

    public PlayerTank getPlayer() {
        return player;
    }
    
    public void handleInput() {
        if (player.isUpgradeSelectionPending()) {
            // Handle keyboard input for upgrade selection
            if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.NUM_1)) {
                player.selectUpgrade(0); // Health
            } else if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.NUM_2)) {
                player.selectUpgrade(1); // Damage
            } else if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.NUM_3)) {
                player.selectUpgrade(2); // Speed
            }
            
            // Alternative: Handle mouse clicks on the upgrade options
            if (Gdx.input.isTouched()) {
                float touchX = Gdx.input.getX();
                float touchY = Gdx.graphics.getHeight() - Gdx.input.getY(); // Convert to world coordinates
                
                float screenWidth = Gdx.graphics.getWidth();
                float screenHeight = Gdx.graphics.getHeight();
                
                float optionWidth = 200;
                float optionHeight = 50;
                float spacing = 20;
                float startX = screenWidth/2 - optionWidth/2;
                float startY = screenHeight/2 + 20;
                
                // Check if click is on Health option (first option)
                if (touchX >= startX && touchX <= startX + optionWidth &&
                    touchY >= startY - optionHeight && touchY <= startY) {
                    player.selectUpgrade(0); // Health
                }
                // Check if click is on Damage option (second option)
                else if (touchX >= startX && touchX <= startX + optionWidth &&
                         touchY >= startY - 2*optionHeight - spacing && touchY <= startY - optionHeight - spacing) {
                    player.selectUpgrade(1); // Damage
                }
                // Check if click is on Speed option (third option)
                else if (touchX >= startX && touchX <= startX + optionWidth &&
                         touchY >= startY - 3*optionHeight - 2*spacing && touchY <= startY - 2*optionHeight - 2*spacing) {
                    player.selectUpgrade(2); // Speed
                }
            }
        }
    }
}
