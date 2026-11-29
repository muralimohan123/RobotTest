package com.example.command;

import com.example.domain.RobotState;
import com.example.domain.World;

public class TurnRight implements Command {

    @Override
    public RobotState execute(RobotState state, World world) {
        return state.turnRight();
    }
}
