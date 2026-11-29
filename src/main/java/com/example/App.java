package com.example;

import java.util.ArrayList;
import java.util.List;

public class App {

    private final InputParser parser;
    private final RobotRunner runner;
    private final RobotStateFormatter formatter;

    public App(InputParser parser, RobotRunner runner, RobotStateFormatter formatter) {
        this.parser = parser;
        this.runner = runner;
        this.formatter = formatter;
    }

    public List<String> run(List<String> inputLines) {
        InputMission mission = parser.parse(inputLines);

        List<String> output = new ArrayList<>();
        for (InputMission.Robot robot : mission.robots()) {
            RobotState finalState = runner.run(robot.start(), robot.instructions(), mission.world());
            output.add(formatter.format(finalState));
        }
        return output;
    }
}
