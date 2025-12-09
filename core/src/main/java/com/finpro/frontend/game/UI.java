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
        int level = (int)player.getLevel();
        String levelText = "Level: " + level;

        // Draw simple text representation using lines
        // In a real implementation, you'd use BitmapFont
        // For now, we'll just draw a simple representation
        float textX = x + 50; // Approximate position for text
        float textY = y + 15; // Approximate position for text
        shapeRenderer.setColor(Color.WHITE);
        
        // Draw the level number using the existing digit drawing functionality
        drawSimpleNumber(shapeRenderer, level, textX, textY);
    }

    private void renderExperienceText(ShapeRenderer shapeRenderer) {
        float x = 10;
        float y = 95; // Position from bottom of screen
        
        // Draw experience text as points
        int expPoints = (int)player.getExperience();
        String expText = String.format("%d Point(s)", expPoints);
        
        // Draw simple text representation using lines
        shapeRenderer.setColor(Color.WHITE);
        
        // Draw the experience points using the existing digit drawing functionality
        float textX = x + 50; // Approximate position for text
        float textY = y + 15; // Approximate position for text
        
        // Draw the experience number using the existing digit drawing functionality
        drawSimpleNumber(shapeRenderer, expPoints, textX, textY);
    }
    
    // Helper method to draw simple text representation using lines
    private void drawSimpleNumber(ShapeRenderer shapeRenderer, int number, float x, float y) {
        // Convert number to string and draw each digit
        String numStr = String.valueOf(number);
        float charSpacing = 10f;
        
        for (int i = 0; i < numStr.length(); i++) {
            char c = numStr.charAt(i);
            drawDigit(shapeRenderer, c, x + i * charSpacing, y);
        }
    }
    
    // Method to draw individual digits using lines
    private void drawDigit(ShapeRenderer shapeRenderer, char digit, float x, float y) {
        float segmentWidth = 4f;
        float segmentHeight = 8f;
        float thickness = 2f;
        
        shapeRenderer.setColor(Color.WHITE);
        
        // Draw segments to form digits
        switch (digit) {
            case '0':
                // Top horizontal
                shapeRenderer.rectLine(x, y, x + segmentWidth, y, thickness);
                // Bottom horizontal
                shapeRenderer.rectLine(x, y - segmentHeight * 2, x + segmentWidth, y - segmentHeight * 2, thickness);
                // Left top vertical
                shapeRenderer.rectLine(x, y, x, y - segmentHeight, thickness);
                // Left bottom vertical
                shapeRenderer.rectLine(x, y - segmentHeight, x, y - segmentHeight * 2, thickness);
                // Right top vertical
                shapeRenderer.rectLine(x + segmentWidth, y, x + segmentWidth, y - segmentHeight, thickness);
                // Right bottom vertical
                shapeRenderer.rectLine(x + segmentWidth, y - segmentHeight, x + segmentWidth, y - segmentHeight * 2, thickness);
                break;
            case '1':
                // Right top vertical
                shapeRenderer.rectLine(x + segmentWidth, y, x + segmentWidth, y - segmentHeight, thickness);
                // Right bottom vertical
                shapeRenderer.rectLine(x + segmentWidth, y - segmentHeight, x + segmentWidth, y - segmentHeight * 2, thickness);
                break;
            case '2':
                // Top horizontal
                shapeRenderer.rectLine(x, y, x + segmentWidth, y, thickness);
                // Middle horizontal
                shapeRenderer.rectLine(x, y - segmentHeight, x + segmentWidth, y - segmentHeight, thickness);
                // Bottom horizontal
                shapeRenderer.rectLine(x, y - segmentHeight * 2, x + segmentWidth, y - segmentHeight * 2, thickness);
                // Right top vertical
                shapeRenderer.rectLine(x + segmentWidth, y, x + segmentWidth, y - segmentHeight, thickness);
                // Left bottom vertical
                shapeRenderer.rectLine(x, y - segmentHeight, x, y - segmentHeight * 2, thickness);
                break;
            case '3':
                // Top horizontal
                shapeRenderer.rectLine(x, y, x + segmentWidth, y, thickness);
                // Middle horizontal
                shapeRenderer.rectLine(x, y - segmentHeight, x + segmentWidth, y - segmentHeight, thickness);
                // Bottom horizontal
                shapeRenderer.rectLine(x, y - segmentHeight * 2, x + segmentWidth, y - segmentHeight * 2, thickness);
                // Right top vertical
                shapeRenderer.rectLine(x + segmentWidth, y, x + segmentWidth, y - segmentHeight, thickness);
                // Right bottom vertical
                shapeRenderer.rectLine(x + segmentWidth, y - segmentHeight, x + segmentWidth, y - segmentHeight * 2, thickness);
                break;
            case '4':
                // Middle horizontal
                shapeRenderer.rectLine(x, y - segmentHeight, x + segmentWidth, y - segmentHeight, thickness);
                // Left top vertical
                shapeRenderer.rectLine(x, y, x, y - segmentHeight, thickness);
                // Right top vertical
                shapeRenderer.rectLine(x + segmentWidth, y, x + segmentWidth, y - segmentHeight, thickness);
                // Right bottom vertical
                shapeRenderer.rectLine(x + segmentWidth, y - segmentHeight, x + segmentWidth, y - segmentHeight * 2, thickness);
                break;
            case '5':
                // Top horizontal
                shapeRenderer.rectLine(x, y, x + segmentWidth, y, thickness);
                // Middle horizontal
                shapeRenderer.rectLine(x, y - segmentHeight, x + segmentWidth, y - segmentHeight, thickness);
                // Bottom horizontal
                shapeRenderer.rectLine(x, y - segmentHeight * 2, x + segmentWidth, y - segmentHeight * 2, thickness);
                // Left top vertical
                shapeRenderer.rectLine(x, y, x, y - segmentHeight, thickness);
                // Right bottom vertical
                shapeRenderer.rectLine(x + segmentWidth, y - segmentHeight, x + segmentWidth, y - segmentHeight * 2, thickness);
                break;
            case '6':
                // Top horizontal
                shapeRenderer.rectLine(x, y, x + segmentWidth, y, thickness);
                // Middle horizontal
                shapeRenderer.rectLine(x, y - segmentHeight, x + segmentWidth, y - segmentHeight, thickness);
                // Bottom horizontal
                shapeRenderer.rectLine(x, y - segmentHeight * 2, x + segmentWidth, y - segmentHeight * 2, thickness);
                // Left top vertical
                shapeRenderer.rectLine(x, y, x, y - segmentHeight, thickness);
                // Left bottom vertical
                shapeRenderer.rectLine(x, y - segmentHeight, x, y - segmentHeight * 2, thickness);
                // Right bottom vertical
                shapeRenderer.rectLine(x + segmentWidth, y - segmentHeight, x + segmentWidth, y - segmentHeight * 2, thickness);
                break;
            case '7':
                // Top horizontal
                shapeRenderer.rectLine(x, y, x + segmentWidth, y, thickness);
                // Right top vertical
                shapeRenderer.rectLine(x + segmentWidth, y, x + segmentWidth, y - segmentHeight, thickness);
                // Right bottom vertical
                shapeRenderer.rectLine(x + segmentWidth, y - segmentHeight, x + segmentWidth, y - segmentHeight * 2, thickness);
                break;
            case '8':
                // Top horizontal
                shapeRenderer.rectLine(x, y, x + segmentWidth, y, thickness);
                // Middle horizontal
                shapeRenderer.rectLine(x, y - segmentHeight, x + segmentWidth, y - segmentHeight, thickness);
                // Bottom horizontal
                shapeRenderer.rectLine(x, y - segmentHeight * 2, x + segmentWidth, y - segmentHeight * 2, thickness);
                // Left top vertical
                shapeRenderer.rectLine(x, y, x, y - segmentHeight, thickness);
                // Left bottom vertical
                shapeRenderer.rectLine(x, y - segmentHeight, x, y - segmentHeight * 2, thickness);
                // Right top vertical
                shapeRenderer.rectLine(x + segmentWidth, y, x + segmentWidth, y - segmentHeight, thickness);
                // Right bottom vertical
                shapeRenderer.rectLine(x + segmentWidth, y - segmentHeight, x + segmentWidth, y - segmentHeight * 2, thickness);
                break;
            case '9':
                // Top horizontal
                shapeRenderer.rectLine(x, y, x + segmentWidth, y, thickness);
                // Middle horizontal
                shapeRenderer.rectLine(x, y - segmentHeight, x + segmentWidth, y - segmentHeight, thickness);
                // Bottom horizontal
                shapeRenderer.rectLine(x, y - segmentHeight * 2, x + segmentWidth, y - segmentHeight * 2, thickness);
                // Left top vertical
                shapeRenderer.rectLine(x, y, x, y - segmentHeight, thickness);
                // Right top vertical
                shapeRenderer.rectLine(x + segmentWidth, y, x + segmentWidth, y - segmentHeight, thickness);
                // Right bottom vertical
                shapeRenderer.rectLine(x + segmentWidth, y - segmentHeight, x + segmentWidth, y - segmentHeight * 2, thickness);
                break;
        }
    }

    // Helper method to draw simple text representation
    private void drawText(ShapeRenderer shapeRenderer, String text, float x, float y) {
        // This is a placeholder method to represent text drawing
        // In a real implementation, BitmapFont would be used
    }

    public PlayerTank getPlayer() {
        return player;
    }
}
