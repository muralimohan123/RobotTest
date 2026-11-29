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
        requireActive();
        return new RobotState(position, orientation.left());
    }

    public RobotState turnRight() {
        requireActive();
        return new RobotState(position, orientation.right());
    }

    public RobotState moveTo(Position newPosition) {
        requireActive();
        return new RobotState(newPosition, orientation);
    }

    public RobotState markLost() {
        requireActive();
        return new RobotState(position, orientation, true);
    }

    public void requireActive() {
        if (lost) {
            throw new IllegalStateException("Robot is lost");
        }
    }
}
