package com.example.command;

import java.util.Map;

public class CommandRegistry {

    private final Map<Character, Command> commands;

    public CommandRegistry(Map<Character, Command> commands) {
        this.commands = Map.copyOf(commands);
    }

    public static CommandRegistry standard() {
        return new CommandRegistry(Map.of(
                'L', new TurnLeft(),
                'R', new TurnRight(),
                'F', new Forward()));
    }

    public Command get(char symbol) {
        Command command = commands.get(symbol);
        if (command == null) {
            throw new IllegalArgumentException("Unknown command: '" + symbol + "'");
        }
        return command;
    }
}
