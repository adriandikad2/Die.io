package com.finpro.frontend.game.input;

import com.finpro.frontend.game.commands.Command;

public class InputHandler {
    private Command command;

    public void setCommand(Command command) {
        this.command = command;
    }

    public void handle(float deltaTime) {
        if (command != null) {
            command.execute(deltaTime);
        }
    }
}

