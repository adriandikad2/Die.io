package com.finpro.frontend.game.commands;

import com.badlogic.gdx.math.Vector2;
import com.finpro.frontend.game.entities.Tank;

public class MoveCommand implements Command {
    private Tank tank;
    private Vector2 direction;

    public MoveCommand(Tank tank, Vector2 direction) {
        this.tank = tank;
        this.direction = new Vector2(direction);
    }

    @Override
    public void execute(float deltaTime) {
        tank.move(direction, deltaTime);
    }
}
