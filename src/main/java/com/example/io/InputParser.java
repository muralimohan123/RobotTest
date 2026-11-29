package com.example.io;

import com.example.domain.Orientation;
import com.example.domain.Position;
import com.example.domain.RobotState;
import com.example.domain.World;
import java.util.ArrayList;
import java.util.List;

public class InputParser {

    static final int MAX_COORDINATE = 50;
    static final int INSTRUCTIONS_LENGTH_LIMIT = 100;

    public InputMission parse(List<String> lines) {
        int end = lines.size();
        while (end > 0 && lines.get(end - 1).isBlank()) {
            end--;
        }
        if (end == 0) {
            throw new IllegalArgumentException("Input is empty: expected the world size on the first line");
        }

        World world = parseWorld(lines.get(0));

        List<InputMission.Robot> robots = new ArrayList<>();
        for (int i = 1; i < end; i += 2) {
            int positionLine = i + 1;
            int instructionsLine = i + 2;
            if (i + 1 >= end) {
                throw error(positionLine, "missing instructions for the robot");
            }
            RobotState start = parseStart(positionLine, lines.get(i), world);
            String instructions = parseInstructions(instructionsLine, lines.get(i + 1));
            robots.add(new InputMission.Robot(start, instructions));
        }
        return new InputMission(world, robots);
    }

    private World parseWorld(String line) {
        String[] tokens = tokens(line);
        if (tokens.length != 2) {
            throw error(1, "expected the world size as 'maxX maxY' but was '" + line.trim() + "'");
        }
        int maxX = parseInt(1, tokens[0]);
        int maxY = parseInt(1, tokens[1]);
        if (maxX > MAX_COORDINATE || maxY > MAX_COORDINATE) {
            throw error(1, "world size must not exceed " + MAX_COORDINATE
                    + " but was '" + maxX + " " + maxY + "'");
        }
        try {
            return new World(maxX, maxY);
        } catch (IllegalArgumentException e) {
            throw error(1, e.getMessage());
        }
    }

    private RobotState parseStart(int lineNumber, String line, World world) {
        String[] tokens = tokens(line);
        if (tokens.length != 3 || tokens[2].length() != 1) {
            throw error(lineNumber, "expected the robot position as 'x y O' but was '" + line.trim() + "'");
        }
        Position position = new Position(parseInt(lineNumber, tokens[0]), parseInt(lineNumber, tokens[1]));
        Orientation orientation = parseOrientation(lineNumber, tokens[2].charAt(0));
        if (!world.contains(position)) {
            throw error(lineNumber, "start position " + position.x() + " " + position.y()
                    + " is outside the world");
        }
        return new RobotState(position, orientation);
    }

    private String parseInstructions(int lineNumber, String line) {
        String instructions = line.trim();
        if (instructions.length() >= INSTRUCTIONS_LENGTH_LIMIT) {
            throw error(lineNumber, "instructions must be shorter than " + INSTRUCTIONS_LENGTH_LIMIT
                    + " characters but were " + instructions.length());
        }
        return instructions;
    }

    private Orientation parseOrientation(int lineNumber, char symbol) {
        try {
            return Orientation.fromChar(symbol);
        } catch (IllegalArgumentException e) {
            throw error(lineNumber, e.getMessage());
        }
    }

    private int parseInt(int lineNumber, String token) {
        try {
            return Integer.parseInt(token);
        } catch (NumberFormatException e) {
            throw error(lineNumber, "expected a whole number but was '" + token + "'");
        }
    }

    private String[] tokens(String line) {
        return line.trim().split("\\s+");
    }

    private IllegalArgumentException error(int lineNumber, String message) {
        return new IllegalArgumentException("Line " + lineNumber + ": " + message);
    }
}
