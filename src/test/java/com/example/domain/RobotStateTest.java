package com.example.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class RobotStateTest {

    private static final Position START = new Position(3, 2);

    private final RobotState lost = new RobotState(START, Orientation.N).markLost();

    @Test
    public void newStateIsNotLost() {
        assertFalse(new RobotState(START, Orientation.N).lost());
    }

    @Test
    public void rejectsNullPosition() {
        assertThrows(NullPointerException.class, () -> new RobotState(null, Orientation.N));
    }

    @Test
    public void rejectsNullOrientation() {
        assertThrows(NullPointerException.class, () -> new RobotState(START, null));
    }

    @Test
    public void turnLeftChangesOnlyOrientation() {
        RobotState turned = new RobotState(START, Orientation.N).turnLeft();

        assertEquals(new RobotState(START, Orientation.W), turned);
    }

    @Test
    public void turnRightChangesOnlyOrientation() {
        RobotState turned = new RobotState(START, Orientation.N).turnRight();

        assertEquals(new RobotState(START, Orientation.E), turned);
    }

    @Test
    public void moveToChangesOnlyPosition() {
        RobotState moved = new RobotState(START, Orientation.N).moveTo(new Position(3, 3));

        assertEquals(new RobotState(new Position(3, 3), Orientation.N), moved);
    }

    @Test
    public void markLostKeepsLastPositionAndOrientation() {
        assertTrue(lost.lost());
        assertEquals(START, lost.position());
        assertEquals(Orientation.N, lost.orientation());
    }

    @Test
    public void transitionsDoNotMutateOriginal() {
        RobotState original = new RobotState(START, Orientation.N);

        original.turnLeft();
        original.turnRight();
        original.moveTo(new Position(0, 0));
        original.markLost();

        assertEquals(new RobotState(START, Orientation.N), original);
    }

    @Test
    public void lostRobotIgnoresTurnLeft() {
        assertEquals(lost, lost.turnLeft());
    }

    @Test
    public void lostRobotIgnoresTurnRight() {
        assertEquals(lost, lost.turnRight());
    }

    @Test
    public void lostRobotIgnoresMoveTo() {
        assertEquals(lost, lost.moveTo(new Position(0, 0)));
    }

    @Test
    public void lostRobotIgnoresBeingLostAgain() {
        assertEquals(lost, lost.markLost());
    }
}
