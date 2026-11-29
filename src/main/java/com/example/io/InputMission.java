package com.example.io;

import com.example.domain.RobotState;
import com.example.domain.World;
import java.util.List;

public record InputMission(World world, List<Robot> robots) {

    public InputMission {
        robots = List.copyOf(robots);
    }

    public record Robot(RobotState start, String instructions) {
    }
}
