package com.finpro.frontend.game.commands;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Vector2;
import com.finpro.frontend.game.entities.PlayerTank;

public class MoveCommand implements Command {
    private PlayerTank playerTank;
    private Vector2 movement;
    private float deltaTime;

    public MoveCommand(PlayerTank player, Vector2 movement, float deltaTime) {
        this.playerTank = player;
        this.movement = movement;
        this.deltaTime = deltaTime;
    }

    @Override
    public void execute() {
        playerTank.move(movement, deltaTime);
    }
}
