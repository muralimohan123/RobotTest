package com.example.domain;

public enum Orientation {
    N(0, 1),
    E(1, 0),
    S(0, -1),
    W(-1, 0);

    private final int xStep;
    private final int yStep;

    Orientation(int xStep, int yStep) {
        this.xStep = xStep;
        this.yStep = yStep;
    }

    public Orientation left() {
        return switch (this) {
            case N -> W;
            case W -> S;
            case S -> E;
            case E -> N;
        };
    }

    public Orientation right() {
        return switch (this) {
            case N -> E;
            case E -> S;
            case S -> W;
            case W -> N;
        };
    }

    public Position forwardFrom(Position position) {
        return position.translate(xStep, yStep);
    }

    public static Orientation fromChar(char symbol) {
        return switch (symbol) {
            case 'N' -> N;
            case 'E' -> E;
            case 'S' -> S;
            case 'W' -> W;
            default -> throw new IllegalArgumentException("Unknown orientation: '" + symbol + "'");
        };
    }
}
