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
    // Vertical positions for upgrade labels (calculated during ShapeRenderer pass, drawn during SpriteBatch pass)
    private float upgradeTitleY;
    private float upgradeLabel1Y;
    private float upgradeLabel2Y;
    private float upgradeLabel3Y;

    public UI(PlayerTank player) {
        this.player = player;
    }

    public void setFont(BitmapFont font) {
        this.font = font;
    }

    public void setSpriteBatch(SpriteBatch spriteBatch) {
        this.spriteBatch = spriteBatch;
    }

    private float getUIScale() {
        float screenWidth = Gdx.graphics.getWidth();
        float baseWidth = 1920f;  // Reference resolution (1080p)
        return screenWidth / baseWidth;
    }

    public void render(ShapeRenderer shapeRenderer) {
        float scale = getUIScale();
        float screenHeight = Gdx.graphics.getHeight();

        float scoreBoxX = 15 * scale;
        float scoreBoxWidth = 200 * scale;
        float scoreBoxHeight = 45 * scale;
        float scoreBoxY = screenHeight - scoreBoxHeight - (15 * scale);

        // Background for score
        shapeRenderer.setColor(0f, 0f, 0f, 0.6f);
        shapeRenderer.rect(scoreBoxX, scoreBoxY, scoreBoxWidth, scoreBoxHeight);
        // Border
        shapeRenderer.setColor(Color.WHITE);
        shapeRenderer.rectLine(scoreBoxX, scoreBoxY, scoreBoxX + scoreBoxWidth, scoreBoxY, 2);
        shapeRenderer.rectLine(scoreBoxX, scoreBoxY + scoreBoxHeight, scoreBoxX + scoreBoxWidth, scoreBoxY + scoreBoxHeight, 2);
        shapeRenderer.rectLine(scoreBoxX, scoreBoxY, scoreBoxX, scoreBoxY + scoreBoxHeight, 2);
        shapeRenderer.rectLine(scoreBoxX + scoreBoxWidth, scoreBoxY, scoreBoxX + scoreBoxWidth, scoreBoxY + scoreBoxHeight, 2);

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

        // Draw current score in top-left (inside the box drawn in render())
        float scale = getUIScale();
        float screenHeight = Gdx.graphics.getHeight();
        String scoreText = "Score: " + player.getScore();
        font.setColor(Color.WHITE);
        font.getData().setScale(1.4f * scale);

        // Vertical-center the text inside the score box drawn in render()
        float scoreBoxX = 15 * scale;
        float scoreBoxWidth = 200 * scale;
        float scoreBoxHeight = 45 * scale;
        float scoreBoxY = screenHeight - scoreBoxHeight - (15 * scale);
        com.badlogic.gdx.graphics.g2d.GlyphLayout layout = new com.badlogic.gdx.graphics.g2d.GlyphLayout();
        layout.setText(font, scoreText);

        float textX = scoreBoxX + (12 * scale);  // Left padding
        float textY = scoreBoxY + (scoreBoxHeight / 2f) + (layout.height / 2f) - (font.getDescent() * 0.5f);

        float scoreTextX = scoreBoxX + 8f; // small left padding
        float scoreTextY = scoreBoxY + (scoreBoxHeight + layout.height) / 2f;
        font.draw(spriteBatch, scoreText, scoreTextX, scoreTextY);

        // Render health text
        renderHealthText();

        // Render level text
        renderLevelText();

        // Render experience text
        renderExperienceText();

        // Render upgrade selection text if pending (labels drawn here using sprite batch)
        if (player.isUpgradeSelectionPending()) {
            font.setColor(Color.WHITE);

            // Title (larger)
            font.getData().setScale(2.5f * scale);  // Increased from 1.4f
            String title = "SELECT AN UPGRADE";
            com.badlogic.gdx.graphics.g2d.GlyphLayout titleLayout = new com.badlogic.gdx.graphics.g2d.GlyphLayout(font, title);
            float titleX = Gdx.graphics.getWidth() / 2f - titleLayout.width / 2f;
            font.draw(spriteBatch, title, titleX, upgradeTitleY);

            // Option labels (slightly smaller) - center them inside the colored buttons
            font.getData().setScale(1.6f * scale);
            String s1 = "Health Upgrade";
            String s2 = "Damage Upgrade";
            String s3 = "Speed Upgrade";

            com.badlogic.gdx.graphics.g2d.GlyphLayout l1 = new com.badlogic.gdx.graphics.g2d.GlyphLayout(font, s1);
            com.badlogic.gdx.graphics.g2d.GlyphLayout l2 = new com.badlogic.gdx.graphics.g2d.GlyphLayout(font, s2);
            com.badlogic.gdx.graphics.g2d.GlyphLayout l3 = new com.badlogic.gdx.graphics.g2d.GlyphLayout(font, s3);

            float optionWidth = 350 * scale;
            float startX = Gdx.graphics.getWidth() / 2f - optionWidth / 2f;

            float label1X = startX + optionWidth / 2f - l1.width / 2f;
            float label2X = startX + optionWidth / 2f - l2.width / 2f;
            float label3X = startX + optionWidth / 2f - l3.width / 2f;

            font.draw(spriteBatch, s1, label1X, upgradeLabel1Y);
            font.draw(spriteBatch, s2, label2X, upgradeLabel2Y);
            font.draw(spriteBatch, s3, label3X, upgradeLabel3Y);
        }
    }

    private void renderUpgradeSelection(ShapeRenderer shapeRenderer) {
        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();

        float scale = getUIScale();

        // Render a centered popup panel (not a full-screen overlay)

        float optionWidth = 350 * scale;
        float optionHeight = 80 * scale;
        float spacing = 30 * scale;
        float padding = 40 * scale;

        float panelWidth = optionWidth + padding * 2;
        float panelHeight = 3 * optionHeight + 2 * spacing + (150 * scale);
        float panelX = screenWidth / 2 - panelWidth / 2;
        float panelY = screenHeight / 2 - panelHeight / 2;

        // Draw popup background (semi-transparent dark box)
        shapeRenderer.setColor(new Color(0f, 0f, 0f, 0.85f));
        shapeRenderer.rect(panelX, panelY, panelWidth, panelHeight);

        // Border for popup
        shapeRenderer.setColor(Color.WHITE);
        shapeRenderer.rectLine(panelX, panelY, panelX + panelWidth, panelY, 2);
        shapeRenderer.rectLine(panelX, panelY + panelHeight, panelX + panelWidth, panelY + panelHeight, 2);
        shapeRenderer.rectLine(panelX, panelY, panelX, panelY + panelHeight, 2);
        shapeRenderer.rectLine(panelX + panelWidth, panelY, panelX + panelWidth, panelY + panelHeight, 2);

        // store title vertical position for sprite batch pass (title is centered in renderText())
        upgradeTitleY = panelY + panelHeight - (45 * scale); // a bit below the top edge of the panel

        // Draw upgrade options inside the popup
        float startX = screenWidth / 2 - optionWidth / 2;
        float startY = panelY + panelHeight - (110 * scale);

        // Option 1: Health
        shapeRenderer.setColor(Color.RED);
        shapeRenderer.rect(startX, startY - optionHeight, optionWidth, optionHeight);
        shapeRenderer.setColor(Color.WHITE);
        shapeRenderer.rectLine(startX, startY - optionHeight, startX + optionWidth, startY - optionHeight, 2);
        shapeRenderer.rectLine(startX, startY, startX + optionWidth, startY, 2);
        shapeRenderer.rectLine(startX, startY - optionHeight, startX, startY, 2);
        shapeRenderer.rectLine(startX + optionWidth, startY - optionHeight, startX + optionWidth, startY, 2);

        // Store label vertical position for Health option (draw later in spriteBatch pass)
        upgradeLabel1Y = startY - 20;

        // Option 2: Damage
        shapeRenderer.setColor(Color.YELLOW);
        shapeRenderer.rect(startX, startY - 2*optionHeight - spacing, optionWidth, optionHeight);
        shapeRenderer.setColor(Color.WHITE);
        shapeRenderer.rectLine(startX, startY - 2*optionHeight - spacing, startX + optionWidth, startY - 2*optionHeight - spacing, 2);
        shapeRenderer.rectLine(startX, startY - optionHeight - spacing, startX + optionWidth, startY - optionHeight - spacing, 2);
        shapeRenderer.rectLine(startX, startY - 2*optionHeight - spacing, startX, startY - optionHeight - spacing, 2);
        shapeRenderer.rectLine(startX + optionWidth, startY - 2*optionHeight - spacing, startX + optionWidth, startY - optionHeight - spacing, 2);

        // Store label vertical position for Damage option
        upgradeLabel2Y = startY - optionHeight - spacing - 20;

        // Option 3: Speed
        shapeRenderer.setColor(Color.BLUE);
        shapeRenderer.rect(startX, startY - 3*optionHeight - 2*spacing, optionWidth, optionHeight);
        shapeRenderer.setColor(Color.WHITE);
        shapeRenderer.rectLine(startX, startY - 3*optionHeight - 2*spacing, startX + optionWidth, startY - 3*optionHeight - 2*spacing, 2);
        shapeRenderer.rectLine(startX, startY - 2*optionHeight - 2*spacing, startX + optionWidth, startY - 2*optionHeight - 2*spacing, 2);
        shapeRenderer.rectLine(startX, startY - 3*optionHeight - 2*spacing, startX, startY - 2*optionHeight - 2*spacing, 2);
        shapeRenderer.rectLine(startX + optionWidth, startY - 3*optionHeight - 2*spacing, startX + optionWidth, startY - 2*optionHeight - 2*spacing, 2);
        // Store label vertical position for Speed option
        upgradeLabel3Y = startY - 2*optionHeight - 2*spacing - 20;
    }



    private void renderHealthBar(ShapeRenderer shapeRenderer) {
        float scale = getUIScale();

        float barWidth = 300 * scale;
        float barHeight = 28 * scale;
        float x = 10 * scale;
        float y = 30 * scale;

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
        float scale = getUIScale();

        float x = 10 * scale;
        float y = 30 * scale;
        float barWidth = 300 * scale;
        float barHeight = 28 * scale;

        int currentHealth = (int) player.getHealth();
        int maxHealth = (int) player.getMaxHealth();
        String healthText = currentHealth + " / " + maxHealth;

        font.setColor(Color.WHITE);
        font.getData().setScale(1.5f * scale);

        // Center text in health bar
        com.badlogic.gdx.graphics.g2d.GlyphLayout layout = new com.badlogic.gdx.graphics.g2d.GlyphLayout();
        layout.setText(font, healthText);
        float textX = x + (200 - layout.width) / 2;
        float textY = y + barHeight / 2 + layout.height / 2;

        font.draw(spriteBatch, healthText, textX, textY);
    }

    private void renderLevelBox(ShapeRenderer shapeRenderer) {
        float scale = getUIScale();

        float boxSize = 60 * scale;
        float x = 10 * scale;
        float y = 68 * scale;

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
        float scale = getUIScale();

        float boxSize = 60 * scale;
        float x = 10 * scale;
        float y = 68 * scale;

        int level = (int) player.getLevel();
        String levelText = String.valueOf(level);

        font.setColor(Color.CYAN);
        font.getData().setScale(2.5f * scale);  // Big number

        com.badlogic.gdx.graphics.g2d.GlyphLayout layout = new com.badlogic.gdx.graphics.g2d.GlyphLayout();
        layout.setText(font, levelText);
        float textX = x + (boxSize - layout.width) / 2;
        float textY = y + boxSize / 2 + layout.height / 2;

        font.draw(spriteBatch, levelText, textX, textY);
    }

    private void renderExperienceBar(ShapeRenderer shapeRenderer) {
        float scale = getUIScale();

        float barWidth = 230 * scale;
        float barHeight = 28 * scale;
        float x = (10 + 60 + 10) * scale;
        float y = 68 * scale;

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
        float scale = getUIScale();

        float barWidth = 230 * scale;
        float barHeight = 28 * scale;
        float x = (10 + 60 + 10) * scale;
        float y = 68 * scale;

        int currentExp = (int) player.getExperience();
        int expToNext = (int) player.getExperienceToNextLevel();
        String expText = currentExp + " / " + expToNext;

        font.setColor(Color.WHITE);
        font.getData().setScale(1.2f * scale);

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

                // Use the same layout calculations as renderUpgradeSelection() so hitboxes match drawn buttons
                float scale = getUIScale();
                float optionWidth = 350f * scale;
                float optionHeight = 80f * scale;
                float spacing = 30f * scale;

                // padding not needed here; only panelHeight / panelY are used for hit testing
                float panelHeight = 3 * optionHeight + 2 * spacing + (150f * scale);
                float panelY = screenHeight / 2f - panelHeight / 2f;

                float startX = screenWidth / 2f - optionWidth / 2f;
                // place the first option beneath the title area inside the panel (same as render)
                float startY = panelY + panelHeight - (110f * scale);

                // Check if click is on Health option (first option)
                if (touchX >= startX && touchX <= startX + optionWidth &&
                    touchY >= startY - optionHeight && touchY <= startY) {
                    player.selectUpgrade(0); // Health
                }
                // Check if click is on Damage option (second option)
                else if (touchX >= startX && touchX <= startX + optionWidth &&
                         touchY >= startY - 2 * optionHeight - spacing && touchY <= startY - optionHeight - spacing) {
                    player.selectUpgrade(1); // Damage
                }
                // Check if click is on Speed option (third option)
                else if (touchX >= startX && touchX <= startX + optionWidth &&
                         touchY >= startY - 3 * optionHeight - 2 * spacing && touchY <= startY - 2 * optionHeight - 2 * spacing) {
                    player.selectUpgrade(2); // Speed
                }
            }
        }
    }
}
