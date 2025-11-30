package com.finpro.frontend.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.finpro.frontend.game.entities.PlayerTank;

public class UI {
    private PlayerTank player;
    
    public UI(PlayerTank player) {
        this.player = player;
    }
    
    public void render(ShapeRenderer shapeRenderer) {
        // Render health bar
        renderHealthBar(shapeRenderer);
        
        // Render experience bar
        renderExperienceBar(shapeRenderer);
        
        // Render level indicator
        renderLevelIndicator(shapeRenderer);
        
        // Render experience text as points
        renderExperienceText(shapeRenderer);
    }
    
    private void renderHealthBar(ShapeRenderer shapeRenderer) {
        float barWidth = 200;
        float barHeight = 20;
        float x = 10;
        float y = 30; // Position from bottom of screen instead of top
        
        // Background
        shapeRenderer.setColor(Color.DARK_GRAY);
        shapeRenderer.rect(x, y, barWidth, barHeight);
        
        // Health fill
        float healthPercent = player.getHealth() / player.getMaxHealth();
        shapeRenderer.setColor(Color.RED);
        shapeRenderer.rect(x, y, barWidth * healthPercent, barHeight);
        
        // Border
        shapeRenderer.setColor(Color.WHITE);
        shapeRenderer.rectLine(x, y, x + barWidth, y, 2);
        shapeRenderer.rectLine(x, y + barHeight, x + barWidth, y + barHeight, 2);
        shapeRenderer.rectLine(x, y, x, y + barHeight, 2);
        shapeRenderer.rectLine(x + barWidth, y, x + barWidth, y + barHeight, 2);
    }
    
    private void renderExperienceBar(ShapeRenderer shapeRenderer) {
        float barWidth = 200;
        float barHeight = 10;
        float x = 10;
        float y = 60; // Position from bottom of screen
        
        // Background
        shapeRenderer.setColor(Color.DARK_GRAY);
        shapeRenderer.rect(x, y, barWidth, barHeight);
        
        // Experience fill
        float expPercent = player.getExperience() / player.getExperienceToNextLevel();
        if (expPercent > 1) expPercent = 1; // Cap at 100%
        shapeRenderer.setColor(Color.YELLOW);
        shapeRenderer.rect(x, y, barWidth * expPercent, barHeight);
        
        // Border
        shapeRenderer.setColor(Color.WHITE);
        shapeRenderer.rectLine(x, y, x + barWidth, y, 1);
        shapeRenderer.rectLine(x, y + barHeight, x + barWidth, y + barHeight, 1);
        shapeRenderer.rectLine(x, y, x, y + barHeight, 1);
        shapeRenderer.rectLine(x + barWidth, y, x + barWidth, y + barHeight, 1);
    }
    
    private void renderLevelIndicator(ShapeRenderer shapeRenderer) {
        float x = 10;
        float y = 80; // Position from bottom of screen
        
        // Draw level indicator
        String levelText = "Level: " + (int)player.getLevel();
        
        // Draw simple text representation using lines
        // In a real implementation, you'd use BitmapFont
        // For now, we'll just draw a simple representation
        float textX = x + 50; // Approximate position for text
        float textY = y + 15; // Approximate position for text
        shapeRenderer.setColor(Color.WHITE);
        // Draw simple "Level: X" representation using lines
        // This is a visual placeholder for the level text
    }
    
    private void renderExperienceText(ShapeRenderer shapeRenderer) {
        float x = 10;
        float y = 95; // Position from bottom of screen
        
        // Draw experience text as points
        String expText = String.format("%.0f Point(s)", player.getExperience());
        
        // Draw simple text representation using lines
        shapeRenderer.setColor(Color.WHITE);
        // This is a visual placeholder for the experience text
        // In a real implementation, we would use BitmapFont to render the text
        // For now, we'll just draw a visual representation
    }
    
    // Helper method to draw simple text representation
    private void drawText(ShapeRenderer shapeRenderer, String text, float x, float y) {
        // This is a placeholder method to represent text drawing
        // In a real implementation, BitmapFont would be used
    }
}