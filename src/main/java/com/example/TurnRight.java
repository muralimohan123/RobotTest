package com.example;

public class TurnRight implements Command {

    @Override
    public RobotState execute(RobotState state, World world) {
        return state.turnRight();
    }
}
