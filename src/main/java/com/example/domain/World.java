package com.example.domain;

import java.util.HashSet;
import java.util.Set;

public class World {

    private final int maxX;
    private final int maxY;
    private final Set<Position> scents = new HashSet<>();

    public World(int maxX, int maxY) {
        if (maxX < 0 || maxY < 0) {
            throw new IllegalArgumentException(
                    "World bounds must not be negative: " + maxX + " " + maxY);
        }
        this.maxX = maxX;
        this.maxY = maxY;
    }

    public boolean contains(Position position) {
        return position.x() >= 0 && position.x() <= maxX
                && position.y() >= 0 && position.y() <= maxY;
    }

    public boolean hasScent(Position position) {
        return scents.contains(position);
    }

    public void leaveScent(Position position) {
        scents.add(position);
    }
}
