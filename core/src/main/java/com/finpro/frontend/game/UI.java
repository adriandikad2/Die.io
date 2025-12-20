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
        
        // Render upgrade selection if pending
        if (player.isUpgradeSelectionPending()) {
            renderUpgradeSelection(shapeRenderer);
        }
    }
    
    private void renderUpgradeSelection(ShapeRenderer shapeRenderer) {
        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();
        
        // Draw a semi-transparent overlay
        shapeRenderer.setColor(new Color(0, 0, 0, 0.7f));
        shapeRenderer.rect(0, 0, screenWidth, screenHeight);
        
        // Draw title
        shapeRenderer.setColor(Color.WHITE);
        drawText(shapeRenderer, "SELECT AN UPGRADE", screenWidth/2 - 80, screenHeight/2 + 100);
        
        // Draw upgrade options
        float optionWidth = 200;
        float optionHeight = 50;
        float spacing = 20;
        float startX = screenWidth/2 - optionWidth/2;
        float startY = screenHeight/2 + 20;
        
        // Store option positions for click detection
        option1StartX = startX;
        option1StartY = startY - optionHeight;
        option1EndX = startX + optionWidth;
        option1EndY = startY;
        
        option2StartX = startX;
        option2StartY = startY - 2*optionHeight - spacing;
        option2EndX = startX + optionWidth;
        option2EndY = startY - optionHeight - spacing;
        
        option3StartX = startX;
        option3StartY = startY - 3*optionHeight - 2*spacing;
        option3EndX = startX + optionWidth;
        option3EndY = startY - 2*optionHeight - 2*spacing;
        
        // Option 1: Health
        shapeRenderer.setColor(Color.RED);
        shapeRenderer.rect(startX, startY - optionHeight, optionWidth, optionHeight);
        shapeRenderer.setColor(Color.WHITE);
        shapeRenderer.rectLine(startX, startY - optionHeight, startX + optionWidth, startY - optionHeight, 2);
        shapeRenderer.rectLine(startX, startY, startX + optionWidth, startY, 2);
        shapeRenderer.rectLine(startX, startY - optionHeight, startX, startY, 2);
        shapeRenderer.rectLine(startX + optionWidth, startY - optionHeight, startX + optionWidth, startY, 2);
        drawText(shapeRenderer, "Health (+10)", startX + 10, startY - 20);
        
        // Option 2: Damage
        shapeRenderer.setColor(Color.YELLOW);
        shapeRenderer.rect(startX, startY - 2*optionHeight - spacing, optionWidth, optionHeight);
        shapeRenderer.setColor(Color.WHITE);
        shapeRenderer.rectLine(startX, startY - 2*optionHeight - spacing, startX + optionWidth, startY - 2*optionHeight - spacing, 2);
        shapeRenderer.rectLine(startX, startY - optionHeight - spacing, startX + optionWidth, startY - optionHeight - spacing, 2);
        shapeRenderer.rectLine(startX, startY - 2*optionHeight - spacing, startX, startY - optionHeight - spacing, 2);
        shapeRenderer.rectLine(startX + optionWidth, startY - 2*optionHeight - spacing, startX + optionWidth, startY - optionHeight - spacing, 2);
        drawText(shapeRenderer, "Damage (+10)", startX + 10, startY - optionHeight - spacing - 20);
        
        // Option 3: Speed
        shapeRenderer.setColor(Color.BLUE);
        shapeRenderer.rect(startX, startY - 3*optionHeight - 2*spacing, optionWidth, optionHeight);
        shapeRenderer.setColor(Color.WHITE);
        shapeRenderer.rectLine(startX, startY - 3*optionHeight - 2*spacing, startX + optionWidth, startY - 3*optionHeight - 2*spacing, 2);
        shapeRenderer.rectLine(startX, startY - 2*optionHeight - 2*spacing, startX + optionWidth, startY - 2*optionHeight - 2*spacing, 2);
        shapeRenderer.rectLine(startX, startY - 3*optionHeight - 2*spacing, startX, startY - 2*optionHeight - 2*spacing, 2);
        shapeRenderer.rectLine(startX + optionWidth, startY - 3*optionHeight - 2*spacing, startX + optionWidth, startY - 2*optionHeight - 2*spacing, 2);
        drawText(shapeRenderer, "Speed (+10)", startX + 10, startY - 2*optionHeight - 2*spacing - 20);
    }
    
    // Variables to store option positions for click detection
    private float option1StartX, option1StartY, option1EndX, option1EndY;
    private float option2StartX, option2StartY, option2EndX, option2EndY;
    private float option3StartX, option3StartY, option3EndX, option3EndY;
    
    public boolean isMouseOverUpgradeOption(float mouseX, float mouseY) {
        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();
        
        // Convert screen coordinates to UI coordinates (inverted Y-axis)
        float uiMouseY = screenHeight - mouseY;
        
        // Check if mouse is over any of the upgrade options
        boolean overOption1 = (mouseX >= option1StartX && mouseX <= option1EndX &&
                              uiMouseY >= option1StartY - 50 && uiMouseY <= option1StartY);
        boolean overOption2 = (mouseX >= option2StartX && mouseX <= option2EndX &&
                              uiMouseY >= option2StartY - 50 && uiMouseY <= option2StartY);
        boolean overOption3 = (mouseX >= option3StartX && mouseX <= option3EndX &&
                              uiMouseY >= option3StartY - 50 && uiMouseY <= option3StartY);
        
        return overOption1 || overOption2 || overOption3;
    }
    
    public int getClickedUpgradeOption(float mouseX, float mouseY) {
        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();
        
        // Convert screen coordinates to UI coordinates (inverted Y-axis)
        float uiMouseY = screenHeight - mouseY;
        
        // Check which option was clicked
        if (mouseX >= option1StartX && mouseX <= option1EndX &&
            uiMouseY >= option1StartY - 50 && uiMouseY <= option1StartY) {
            return 0; // Health upgrade
        } else if (mouseX >= option2StartX && mouseX <= option2EndX &&
                   uiMouseY >= option2StartY - 50 && uiMouseY <= option2StartY) {
            return 1; // Damage upgrade
        } else if (mouseX >= option3StartX && mouseX <= option3EndX &&
                   uiMouseY >= option3StartY - 50 && uiMouseY <= option3StartY) {
            return 2; // Speed upgrade
        }
        
        return -1; // No option clicked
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
        shapeRenderer.setColor(Color.BLUE);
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

    // Helper method to draw simple text representation using the digit drawing functionality
    private void drawText(ShapeRenderer shapeRenderer, String text, float x, float y) {
        float charWidth = 6f;
        float charHeight = 8f;
        float spacing = 2f;
        float currentX = x;
        
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            
            // Handle special characters and letters
            if (c >= '0' && c <= '9') {
                // Use existing digit drawing method for numbers
                drawDigit(shapeRenderer, c, currentX, y);
                currentX += charWidth + spacing;
            } else if (c == '+') {
                // Draw plus sign
                shapeRenderer.rectLine(currentX + charWidth/2, y - charHeight/4, currentX + charWidth/2, y - 3*charHeight/4, 1); // Vertical line
                shapeRenderer.rectLine(currentX + charWidth/4, y - charHeight/2, currentX + 3*charWidth/4, y - charHeight/2, 1); // Horizontal line
                currentX += charWidth + spacing;
            } else if (c == '(' || c == ')') {
                if (c == '(') {
                    shapeRenderer.rectLine(currentX + charWidth/2, y, currentX, y - charHeight/4, 1); // Upper curve
                    shapeRenderer.rectLine(currentX, y - charHeight/4, currentX, y - 3*charHeight/4, 1); // Middle vertical
                    shapeRenderer.rectLine(currentX, y - 3*charHeight/4, currentX + charWidth/2, y - charHeight, 1); // Lower curve
                } else { // ')'
                    shapeRenderer.rectLine(currentX + charWidth/2, y - charHeight/4, currentX, y, 1); // Upper curve
                    shapeRenderer.rectLine(currentX, y - charHeight/4, currentX, y - 3*charHeight/4, 1); // Middle vertical
                    shapeRenderer.rectLine(currentX + charWidth/2, y - 3*charHeight/4, currentX, y - charHeight, 1); // Lower curve
                }
                currentX += charWidth + spacing;
            } else if (c == ' ') {
                currentX += charWidth + spacing;
            } else {
                // For letters, we'll create simple representations
                drawLetter(shapeRenderer, c, currentX, y, charWidth, charHeight);
                currentX += charWidth + spacing;
            }
        }
    }
    
    // Method to draw simple letter representations
    private void drawLetter(ShapeRenderer shapeRenderer, char c, float x, float y, float w, float h) {
        float halfW = w / 2;
        float thirdH = h / 3;
        float twoThirdH = 2 * h / 3;
        
        switch (Character.toLowerCase(c)) {
            case 'h':
                // Left vertical line
                shapeRenderer.rectLine(x, y, x, y - h, 1);
                // Middle horizontal line
                shapeRenderer.rectLine(x, y - h/2, x + w, y - h/2, 1);
                // Right vertical line
                shapeRenderer.rectLine(x + w, y, x + w, y - h, 1);
                break;
            case 'e':
                // Left vertical line
                shapeRenderer.rectLine(x, y, x, y - h, 1);
                // Top horizontal line
                shapeRenderer.rectLine(x, y, x + w, y, 1);
                // Middle horizontal line
                shapeRenderer.rectLine(x, y - h/2, x + w, y - h/2, 1);
                // Bottom horizontal line
                shapeRenderer.rectLine(x, y - h, x + w, y - h, 1);
                break;
            case 'a':
                // Left diagonal
                shapeRenderer.rectLine(x, y, x + halfW, y - h, 1);
                // Right diagonal
                shapeRenderer.rectLine(x + halfW, y - h, x + w, y, 1);
                // Middle horizontal
                shapeRenderer.rectLine(x + halfW/2, y - h/2, x + w - halfW/2, y - h/2, 1);
                break;
            case 'l':
                // Left vertical line
                shapeRenderer.rectLine(x, y, x, y - h, 1);
                // Bottom horizontal line
                shapeRenderer.rectLine(x, y - h, x + w, y - h, 1);
                break;
            case 't':
                // Top horizontal line
                shapeRenderer.rectLine(x, y, x + w, y, 1);
                // Vertical line
                shapeRenderer.rectLine(x + halfW, y, x + halfW, y - h, 1);
                break;
            case 'd':
                // Left vertical line
                shapeRenderer.rectLine(x, y, x, y - h, 1);
                // Top right curve
                shapeRenderer.rectLine(x, y, x + w, y - thirdH, 1);
                // Middle right curve
                shapeRenderer.rectLine(x, y - thirdH, x + w, y - twoThirdH, 1);
                // Bottom right curve
                shapeRenderer.rectLine(x, y - twoThirdH, x + w, y - h, 1);
                break;
            case 'm':
                // Left vertical
                shapeRenderer.rectLine(x, y, x, y - h, 1);
                // Middle vertical
                shapeRenderer.rectLine(x + halfW, y, x + halfW, y - h, 1);
                // Right vertical
                shapeRenderer.rectLine(x + w, y, x + w, y - h, 1);
                // Left peak
                shapeRenderer.rectLine(x, y, x + halfW, y - h/2, 1);
                // Right peak
                shapeRenderer.rectLine(x + halfW, y - h/2, x + w, y, 1);
                break;
            case 'g':
                // Draw O shape first
                shapeRenderer.rectLine(x, y, x, y - h, 1); // Left vertical
                shapeRenderer.rectLine(x, y, x + w, y, 1); // Top horizontal
                shapeRenderer.rectLine(x, y - h, x + w, y - h, 1); // Bottom horizontal
                shapeRenderer.rectLine(x + w, y, x + w, y - h, 1); // Right vertical
                // Then add internal part
                shapeRenderer.rectLine(x + halfW, y - h/2, x + w, y - h/2, 1); // Middle horizontal
                break;
            case 's':
                // Top horizontal
                shapeRenderer.rectLine(x, y, x + w, y, 1);
                // Middle horizontal
                shapeRenderer.rectLine(x, y - h/2, x + w, y - h/2, 1);
                // Bottom horizontal
                shapeRenderer.rectLine(x, y - h, x + w, y - h, 1);
                // Left top vertical
                shapeRenderer.rectLine(x, y, x, y - h/2, 1);
                // Right bottom vertical
                shapeRenderer.rectLine(x + w, y - h/2, x + w, y - h, 1);
                break;
            case 'p':
                // Left vertical
                shapeRenderer.rectLine(x, y, x, y - h, 1);
                // Top horizontal
                shapeRenderer.rectLine(x, y, x + w, y, 1);
                // Middle horizontal
                shapeRenderer.rectLine(x, y - h/2, x + w, y - h/2, 1);
                // Right vertical (top half)
                shapeRenderer.rectLine(x + w, y, x + w, y - h/2, 1);
                break;
            case 'u':
                // Left vertical
                shapeRenderer.rectLine(x, y, x, y - h, 1);
                // Right vertical
                shapeRenderer.rectLine(x + w, y, x + w, y - h, 1);
                // Bottom horizontal
                shapeRenderer.rectLine(x, y - h, x + w, y - h, 1);
                break;
            case 'n':
                // Left vertical
                shapeRenderer.rectLine(x, y, x, y - h, 1);
                // Right vertical
                shapeRenderer.rectLine(x + w, y, x + w, y - h, 1);
                // Diagonal
                shapeRenderer.rectLine(x, y, x + w, y - h, 1);
                break;
            case 'v':
                // Left diagonal
                shapeRenderer.rectLine(x, y, x + halfW, y - h, 1);
                // Right diagonal
                shapeRenderer.rectLine(x + halfW, y - h, x + w, y, 1);
                break;
            case 'i':
                // Vertical line
                shapeRenderer.rectLine(x + halfW, y, x + halfW, y - h, 1);
                break;
            case 'c':
                // Top horizontal
                shapeRenderer.rectLine(x, y, x + w, y, 1);
                // Bottom horizontal
                shapeRenderer.rectLine(x, y - h, x + w, y - h, 1);
                // Left vertical
                shapeRenderer.rectLine(x, y, x, y - h, 1);
                break;
            case 'r':
                // Left vertical
                shapeRenderer.rectLine(x, y, x, y - h, 1);
                // Top horizontal
                shapeRenderer.rectLine(x, y, x + w, y, 1);
                // Middle horizontal
                shapeRenderer.rectLine(x, y - h/2, x + w, y - h/2, 1);
                // Right vertical (top half)
                shapeRenderer.rectLine(x + w, y, x + w, y - h/2, 1);
                // Diagonal (bottom right)
                shapeRenderer.rectLine(x + w, y - h/2, x, y - h, 1);
                break;
            default:
                // For unhandled characters, draw a simple box
                shapeRenderer.rectLine(x, y, x + w, y, 1);
                shapeRenderer.rectLine(x, y, x, y - h, 1);
                break;
        }
    }

    public PlayerTank getPlayer() {
        return player;
    }
}
