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
    }

    public void renderText() {
        if (font == null || spriteBatch == null) return;

        // Render health text
        renderHealthText();

        // Render level text
        renderLevelText();

        // Render experience text
        renderExperienceText();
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
}
