package com.example.io;

import com.example.domain.Orientation;
import com.example.domain.Position;
import com.example.domain.RobotState;
import org.junit.jupiter.api.Test;

import static com.example.domain.Orientation.E;
import static com.example.domain.Orientation.N;
import static com.example.domain.Orientation.S;
import static com.example.domain.Orientation.W;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class RobotStateFormatterTest {

    private final RobotStateFormatter formatter = new RobotStateFormatter();

    @Test
    public void formatsPositionAndOrientation() {
        assertEquals("1 1 E", formatter.format(at(1, 1, E)));
    }

    @Test
    public void formatsEveryOrientation() {
        assertEquals("2 3 N", formatter.format(at(2, 3, N)));
        assertEquals("2 3 E", formatter.format(at(2, 3, E)));
        assertEquals("2 3 S", formatter.format(at(2, 3, S)));
        assertEquals("2 3 W", formatter.format(at(2, 3, W)));
    }

    @Test
    public void appendsLostForALostRobot() {
        assertEquals("3 3 N LOST", formatter.format(at(3, 3, N).markLost()));
    }

    @Test
    public void formatsMultiDigitCoordinates() {
        assertEquals("50 50 S", formatter.format(at(50, 50, S)));
    }

    @Test
    public void formatsOrigin() {
        assertEquals("0 0 N", formatter.format(at(0, 0, N)));
    }

    private static RobotState at(int x, int y, Orientation orientation) {
        return new RobotState(new Position(x, y), orientation);
    }
}
