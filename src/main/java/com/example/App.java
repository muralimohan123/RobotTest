package com.example;

import com.example.command.RobotRunner;
import com.example.domain.RobotState;
import com.example.io.InputMission;
import com.example.io.InputParser;
import com.example.io.RobotStateFormatter;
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
