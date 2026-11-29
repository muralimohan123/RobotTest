package com.example;

@FunctionalInterface
public interface Command {

    RobotState execute(RobotState state, World world);
}
