package com.finpro.frontend.game.states;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public interface GameState {
    void enter();
    void update(float deltaTime);
    void render(ShapeRenderer shapeRenderer);
    void renderText(SpriteBatch batch, BitmapFont font);
    void dispose();
    void exit();
}
