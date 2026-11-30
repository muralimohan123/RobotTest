package com.example.domain;

import java.util.Objects;

public record RobotState(Position position, Orientation orientation, boolean lost) {

    public RobotState {
        Objects.requireNonNull(position, "position");
        Objects.requireNonNull(orientation, "orientation");
    }

    public RobotState(Position position, Orientation orientation) {
        this(position, orientation, false);
    }

    public RobotState turnLeft() {
        return lost ? this : new RobotState(position, orientation.left());
    }

    public RobotState turnRight() {
        return lost ? this : new RobotState(position, orientation.right());
    }

    public RobotState moveTo(Position newPosition) {
        return lost ? this : new RobotState(newPosition, orientation);
    }

    public RobotState markLost() {
        return lost ? this : new RobotState(position, orientation, true);
    }
}
