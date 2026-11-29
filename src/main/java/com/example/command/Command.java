package com.example.command;

import com.example.domain.RobotState;
import com.example.domain.World;

@FunctionalInterface
public interface Command {

    RobotState execute(RobotState state, World world);
}
