package com.finpro.frontend.game;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.finpro.frontend.game.entities.*;
import com.finpro.frontend.game.physics.CollisionDetector;
import com.finpro.frontend.game.states.GameStateController;
import com.finpro.frontend.game.states.GameStateType;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameWorld {
    private float worldWidth;
    private float worldHeight;
    private List<Entity> entities;
    private List<Bullet> bullets;
    private List<VisualEffect> visualEffects;
    private PlayerTank player;
    private Random random;
    private GameStateController gameStateController;

    // Text rendering support
    private BitmapFont font;  // ← ADD THIS
    private SpriteBatch spriteBatch;  // ← ADD THIS

    public GameWorld(float worldWidth, float worldHeight) {
        this.worldWidth = worldWidth;
        this.worldHeight = worldHeight;
        this.entities = new ArrayList<>();
        this.bullets = new ArrayList<>();
        this.visualEffects = new ArrayList<>();
        this.random = new Random();

        this.player = new PlayerTank(worldWidth / 2, worldHeight / 2);
        this.entities.add(player);

        createInitialShapes();

        this.gameStateController = new GameStateController(this);
    }

    // ... (rest of existing methods stay the same) ...

    public void render(ShapeRenderer shapeRenderer) {
        // Delegate to state controller (shapes only)
        gameStateController.render(shapeRenderer);
    }

    // NEW METHOD: Render text
    public void renderText() {
        if (spriteBatch != null && font != null) {
            gameStateController.renderText(spriteBatch, font);
        }
    }

    // Setters for font and spriteBatch
    public void setFont(BitmapFont font) {
        this.font = font;
    }

    public void setSpriteBatch(SpriteBatch spriteBatch) {
        this.spriteBatch = spriteBatch;
    }

    // ... (rest of existing code) ...
}
