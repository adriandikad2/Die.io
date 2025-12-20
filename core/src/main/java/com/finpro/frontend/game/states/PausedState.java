package com.finpro.frontend.game.states;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.finpro.frontend.game.GameWorld;

public class PausedState implements GameState {
    private GameWorld gameWorld;
    private GlyphLayout layout;

    public PausedState(GameWorld gameWorld) {
        this.gameWorld = gameWorld;
        this.layout = new GlyphLayout();
    }

    @Override
    public void enter() {
        System.out.println("Entering Paused State");
    }

    @Override
    public void update(float deltaTime) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.P)) {
            gameWorld.getGameStateController().changeState(GameStateType.PLAYING);
        }
    }

    @Override
    public void render(ShapeRenderer shapeRenderer) {
        gameWorld.renderGameWorld(shapeRenderer);

        float centerX = gameWorld.getPlayer().getPosition().x;
        float centerY = gameWorld.getPlayer().getPosition().y;

        shapeRenderer.setColor(0, 0, 0, 0.5f);
        shapeRenderer.rect(centerX - 400, centerY - 300, 800, 600);

        shapeRenderer.setColor(Color.WHITE);
        shapeRenderer.rect(centerX - 100, centerY - 30, 200, 60);
    }

    @Override
    public void renderText(SpriteBatch batch, BitmapFont font) {
        float centerX = gameWorld.getPlayer().getPosition().x;
        float centerY = gameWorld.getPlayer().getPosition().y;

        font.setColor(Color.BLACK);
        font.getData().setScale(2.5f);
        String pausedText = "PAUSED";
        layout.setText(font, pausedText);
        font.draw(batch, pausedText, centerX - layout.width / 2, centerY + 15);

        font.getData().setScale(1.2f);
        font.setColor(Color.WHITE);
        String resumeText = "Press P to Resume";
        layout.setText(font, resumeText);
        font.draw(batch, resumeText, centerX - layout.width / 2, centerY - 80);
    }

    @Override
    public void dispose() {
        //
    }

    @Override
    public void exit() {
        System.out.println("Exiting Paused State");
    }
}
