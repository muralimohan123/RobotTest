package com.example;

public class TurnLeft implements Command {

    @Override
    public RobotState execute(RobotState state, World world) {
        return state.turnLeft();
    }
}
