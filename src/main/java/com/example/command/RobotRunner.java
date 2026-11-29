package com.example.command;

import com.example.domain.RobotState;
import com.example.domain.World;
import java.util.ArrayList;
import java.util.List;

public class RobotRunner {

    private final CommandRegistry registry;

    public RobotRunner(CommandRegistry registry) {
        this.registry = registry;
    }

    public RobotState run(RobotState initial, String instructions, World world) {
        List<Command> commands = resolve(instructions);

        RobotState state = initial;
        for (Command command : commands) {
            if (state.lost()) {
                break;
            }
            state = command.execute(state, world);
        }
        return state;
    }

    private List<Command> resolve(String instructions) {
        List<Command> commands = new ArrayList<>(instructions.length());
        for (int i = 0; i < instructions.length(); i++) {
            try {
                commands.add(registry.get(instructions.charAt(i)));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException(e.getMessage() + " at index " + i, e);
            }
        }
        return commands;
    }
}
