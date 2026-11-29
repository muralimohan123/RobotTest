package com.example.domain;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PositionTest {

    @Test
    public void positionsWithSameCoordinatesAreEqual() {
        assertEquals(new Position(2, 3), new Position(2, 3));
        assertEquals(new Position(2, 3).hashCode(), new Position(2, 3).hashCode());
    }

    @Test
    public void positionsWithDifferentCoordinatesAreNotEqual() {
        assertNotEquals(new Position(2, 3), new Position(3, 2));
    }

    @Test
    public void equalPositionsAreFoundInHashSet() {
        Set<Position> positions = new HashSet<>();
        positions.add(new Position(1, 1));

        assertTrue(positions.contains(new Position(1, 1)));
    }

    @Test
    public void translateReturnsNewPositionOffsetByDeltas() {
        Position original = new Position(2, 3);

        assertEquals(new Position(2, 4), original.translate(0, 1));
        assertEquals(new Position(3, 3), original.translate(1, 0));
        assertEquals(new Position(2, 2), original.translate(0, -1));
        assertEquals(new Position(1, 3), original.translate(-1, 0));
        assertEquals(new Position(2, 3), original);
    }

    @Test
    public void translateCanProduceNegativeCoordinates() {
        assertEquals(new Position(-1, -1), new Position(0, 0).translate(-1, -1));
    }
}
