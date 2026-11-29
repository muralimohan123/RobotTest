package com.example.command;

import com.example.domain.Position;
import com.example.domain.RobotState;
import com.example.domain.World;

public class Forward implements Command {

    @Override
    public RobotState execute(RobotState state, World world) {
        state.requireActive();

        Position next = state.orientation().forwardFrom(state.position());
        if (world.contains(next)) {
            return state.moveTo(next);
        }
        if (world.hasScent(state.position())) {
            return state;
        }
        world.leaveScent(state.position());
        return state.markLost();
    }
}
