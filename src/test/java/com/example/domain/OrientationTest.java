package com.example.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class OrientationTest {

    @Test
    public void leftTurnsAnticlockwise() {
        assertEquals(Orientation.W, Orientation.N.left());
        assertEquals(Orientation.S, Orientation.W.left());
        assertEquals(Orientation.E, Orientation.S.left());
        assertEquals(Orientation.N, Orientation.E.left());
    }

    @Test
    public void rightTurnsClockwise() {
        assertEquals(Orientation.E, Orientation.N.right());
        assertEquals(Orientation.S, Orientation.E.right());
        assertEquals(Orientation.W, Orientation.S.right());
        assertEquals(Orientation.N, Orientation.W.right());
    }

    @Test
    public void fourTurnsInEitherDirectionReturnToStart() {
        for (Orientation orientation : Orientation.values()) {
            assertEquals(orientation, orientation.left().left().left().left());
            assertEquals(orientation, orientation.right().right().right().right());
        }
    }

    @Test
    public void leftAndRightAreInverses() {
        for (Orientation orientation : Orientation.values()) {
            assertEquals(orientation, orientation.left().right());
            assertEquals(orientation, orientation.right().left());
        }
    }

    @Test
    public void forwardFromMovesOneStepInFacingDirection() {
        Position start = new Position(2, 3);

        assertEquals(new Position(2, 4), Orientation.N.forwardFrom(start));
        assertEquals(new Position(3, 3), Orientation.E.forwardFrom(start));
        assertEquals(new Position(2, 2), Orientation.S.forwardFrom(start));
        assertEquals(new Position(1, 3), Orientation.W.forwardFrom(start));
    }

    @Test
    public void parsesEachSymbol() {
        assertEquals(Orientation.N, Orientation.fromChar('N'));
        assertEquals(Orientation.E, Orientation.fromChar('E'));
        assertEquals(Orientation.S, Orientation.fromChar('S'));
        assertEquals(Orientation.W, Orientation.fromChar('W'));
    }

    @Test
    public void rejectsUnknownSymbol() {
        IllegalArgumentException thrown =
                assertThrows(IllegalArgumentException.class, () -> Orientation.fromChar('X'));

        assertEquals("Unknown orientation: 'X'", thrown.getMessage());
    }

    @Test
    public void rejectsLowercaseSymbol() {
        assertThrows(IllegalArgumentException.class, () -> Orientation.fromChar('n'));
    }
}
