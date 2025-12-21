package com.finpro.frontend.game.states;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.finpro.frontend.game.GameWorld;
import com.finpro.frontend.game.entities.PlayerTank;
import com.finpro.frontend.network.LeaderboardClient;
import com.finpro.frontend.network.NetworkManager;

public class GameOverState implements GameState {
    private GameWorld gameWorld;
    private float timeInState;
    private float finalScore;
    private int finalLevel;
    private GlyphLayout layout;  // Center Text
    private LeaderboardClient leaderboardClient;

    public GameOverState(GameWorld gameWorld) {
        this.gameWorld = gameWorld;
        this.layout = new GlyphLayout();
        this.leaderboardClient = new LeaderboardClient(gameWorld.getNetworkManager());
    }

    @Override
    public void enter() {
        System.out.println("=================================");
        System.out.println("        GAME OVER!");
        System.out.println("=================================");
    System.out.println("Final Score: " + gameWorld.getPlayer().getScore());
    System.out.println("Final Level: " + (int)gameWorld.getPlayer().getLevel());
        System.out.println("=================================");
        System.out.println("Press R to Restart");
        System.out.println("Press ESC to Quit");
        System.out.println("=================================");

        timeInState = 0;
        finalScore = gameWorld.getPlayer().getScore();
        finalLevel = (int) gameWorld.getPlayer().getLevel();
        
        // Submit score to leaderboard
        submitScoreToLeaderboard();
    }
    
    private void submitScoreToLeaderboard() {
        PlayerTank player = gameWorld.getPlayer();
        leaderboardClient.submitScore(player, player.getName(), new NetworkManager.HttpResponseListener() {
            @Override
            public void handleHttpResponse(String result) {
                System.out.println("Score submitted successfully: " + result);
            }

            @Override
            public void handleAsyncHttpResponse(String result) {
                System.out.println("Score submission confirmed: " + result);
            }

            @Override
            public void failed(Throwable t) {
                System.err.println("Failed to submit score to leaderboard: " + t.getMessage());
            }
        });
    }

    @Override
    public void update(float deltaTime) {
        timeInState += deltaTime;

        if (Gdx.input.isKeyJustPressed(Input.Keys.R)) {
            System.out.println("Restarting game...");
            gameWorld.reset();
            gameWorld.getGameStateController().changeState(GameStateType.PLAYING);
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            System.out.println("Quitting game...");
            Gdx.app.exit();
        }
    }

    @Override
    public void render(ShapeRenderer shapeRenderer) {
        // Render frozen game world
        gameWorld.renderGameWorld(shapeRenderer);

        float centerX = gameWorld.getPlayer().getPosition().x;
        float centerY = gameWorld.getPlayer().getPosition().y;

        // Semi-transparent overlay
        shapeRenderer.setColor(0, 0, 0, 0.8f);
        shapeRenderer.rect(centerX - 400, centerY - 300, 800, 600);

        // Title panel (RED)
        shapeRenderer.setColor(0.8f, 0.1f, 0.1f, 1f);
        shapeRenderer.rect(centerX - 200, centerY + 100, 400, 80);

        // Stats panel (DARK GRAY)
        shapeRenderer.setColor(0.2f, 0.2f, 0.2f, 1f);
        shapeRenderer.rect(centerX - 200, centerY - 20, 400, 100);

        // Instructions panel (BLUE)
        shapeRenderer.setColor(0f, 0f, 1f, 1f);
        shapeRenderer.rect(centerX - 200, centerY - 150, 400, 100);
    }

    @Override
    public void renderText(SpriteBatch batch, BitmapFont font) {
        float centerX = gameWorld.getPlayer().getPosition().x;
        float centerY = gameWorld.getPlayer().getPosition().y;

        // "GAME OVER" title
        font.setColor(Color.WHITE);
        font.getData().setScale(3f); // Big font
        String gameOverText = "GAME OVER";
        layout.setText(font, gameOverText);
        font.draw(batch, gameOverText, centerX - layout.width / 2, centerY + 150);

        // Score and Level
        font.getData().setScale(1.5f);  // Medium font
        font.setColor(Color.GREEN);
        String scoreText = "Score: " + (int)finalScore;
        layout.setText(font, scoreText);
        font.draw(batch, scoreText, centerX - 180, centerY + 50);

        font.setColor(Color.CYAN);
        String levelText = "Level: " + finalLevel;
        layout.setText(font, levelText);
        font.draw(batch, levelText, centerX + 20, centerY + 50);

        // Instructions
        font.getData().setScale(1.2f); // Small font
        font.setColor(Color.YELLOW);
        String restartText = "Press R to Restart";
        layout.setText(font, restartText);
        font.draw(batch, restartText, centerX - layout.width / 2, centerY - 70);

        font.setColor(Color.RED);
        String quitText = "Press ESC to Quit";
        layout.setText(font, quitText);
        font.draw(batch, quitText, centerX - layout.width / 2, centerY - 110);

        // Blinking "Press R" effect
        if (((int)(timeInState * 2) % 2) == 0) {
            font.setColor(Color.WHITE);
            font.draw(batch, restartText, centerX - layout.width / 2, centerY - 70);
        }
    }

    @Override
    public void dispose() {

    }

    @Override
    public void exit() {
        System.out.println("Exiting Game Over State");
    }
}
