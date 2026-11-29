package com.example.command;

import com.example.domain.Orientation;
import com.example.domain.Position;
import com.example.domain.RobotState;
import com.example.domain.World;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class TurnRightTest {

    private static final Position START = new Position(1, 1);

    private final Command turnRight = new TurnRight();
    private World world;

    @BeforeEach
    public void setUp() {
        world = new World(5, 3);
    }

    @Test
    public void turnsTheRobotNinetyDegreesClockwise() {
        RobotState result = turnRight.execute(new RobotState(START, Orientation.N), world);

        assertEquals(Orientation.E, result.orientation());
    }

    @Test
    public void staysOnTheSameGridPoint() {
        RobotState result = turnRight.execute(new RobotState(START, Orientation.E), world);

        assertEquals(START, result.position());
    }

    @Test
    public void doesNotLeaveAScent() {
        turnRight.execute(new RobotState(START, Orientation.N), world);

        assertFalse(world.hasScent(START));
    }

    @Test
    public void rejectsALostRobot() {
        RobotState lost = new RobotState(START, Orientation.N).markLost();

        assertThrows(IllegalStateException.class, () -> turnRight.execute(lost, world));
    }
}
