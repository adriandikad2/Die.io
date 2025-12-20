package com.finpro.frontend.game.input;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Vector2;
import com.finpro.frontend.game.commands.Command;
import com.finpro.frontend.game.commands.MoveCommand;
import com.finpro.frontend.game.entities.PlayerTank;

public class InputHandler {
    private Command command;

    public void handle(PlayerTank playerTank, float deltaTime) {
        Vector2 movement = new Vector2();

        if (Gdx.input.isKeyPressed(Input.Keys.W)) movement.y += 1;
        if (Gdx.input.isKeyPressed(Input.Keys.S)) movement.y -= 1;
        if (Gdx.input.isKeyPressed(Input.Keys.A)) movement.x -= 1;
        if (Gdx.input.isKeyPressed(Input.Keys.D)) movement.x += 1;

        if (movement.len2() > 0) {
            command = new MoveCommand(playerTank, movement, deltaTime);
            command.execute();
        }
    }
}
