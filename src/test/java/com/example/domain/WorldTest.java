package com.example.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class WorldTest {

    private World world;

    @BeforeEach
    public void setUp() {
        world = new World(5, 3);
    }

    @Test
    public void containsPositionsInsideTheGrid() {
        assertTrue(world.contains(new Position(2, 2)));
    }

    @Test
    public void containsAllFourCorners() {
        assertTrue(world.contains(new Position(0, 0)));
        assertTrue(world.contains(new Position(5, 0)));
        assertTrue(world.contains(new Position(0, 3)));
        assertTrue(world.contains(new Position(5, 3)));
    }

    @Test
    public void doesNotContainPositionsBeyondUpperRightBounds() {
        assertFalse(world.contains(new Position(6, 3)));
        assertFalse(world.contains(new Position(5, 4)));
    }

    @Test
    public void doesNotContainPositionsBelowLowerLeftBounds() {
        assertFalse(world.contains(new Position(-1, 0)));
        assertFalse(world.contains(new Position(0, -1)));
    }

    @Test
    public void worldWithZeroBoundsContainsOnlyOrigin() {
        World single = new World(0, 0);

        assertTrue(single.contains(new Position(0, 0)));
        assertFalse(single.contains(new Position(1, 0)));
        assertFalse(single.contains(new Position(0, 1)));
    }

    @Test
    public void rejectsNegativeBounds() {
        IllegalArgumentException thrown =
                assertThrows(IllegalArgumentException.class, () -> new World(-1, 3));

        assertEquals("World bounds must not be negative: -1 3", thrown.getMessage());
        assertThrows(IllegalArgumentException.class, () -> new World(5, -1));
    }

    @Test
    public void newWorldHasNoScents() {
        assertFalse(world.hasScent(new Position(3, 3)));
    }

    @Test
    public void scentIsRecordedAtThePositionOnly() {
        world.leaveScent(new Position(3, 3));

        assertTrue(world.hasScent(new Position(3, 3)));
        assertFalse(world.hasScent(new Position(3, 2)));
        assertFalse(world.hasScent(new Position(2, 3)));
    }

    @Test
    public void leaveScentIsIdempotent() {
        world.leaveScent(new Position(3, 3));
        world.leaveScent(new Position(3, 3));

        assertTrue(world.hasScent(new Position(3, 3)));
    }

    @Test
    public void scentsAreNotSharedBetweenWorlds() {
        world.leaveScent(new Position(3, 3));

        assertFalse(new World(5, 3).hasScent(new Position(3, 3)));
    }
}
