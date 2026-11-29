package com.example.command;

import com.example.domain.Orientation;
import com.example.domain.Position;
import com.example.domain.RobotState;
import com.example.domain.World;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static com.example.domain.Orientation.E;
import static com.example.domain.Orientation.N;
import static com.example.domain.Orientation.S;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * World is 2x2, so valid points are 0..2 in each direction and (1,1) is the centre:
 *
 * <pre>
 * y=2   .  .  .
 * y=1   .  S  .      S = start (1,1)
 * y=0   .  .  .
 *       x=0 1  2
 * </pre>
 */
public class RobotRunnerTest {

    private final RobotRunner runner = new RobotRunner(CommandRegistry.standard());
    private World world;

    @BeforeEach
    public void setUp() {
        world = new World(2, 2);
    }

    @Test
    public void emptyInstructionsLeaveTheRobotWhereItStarted() {
        assertEquals(at(1, 1, E), run(at(1, 1, E), ""));
    }

    @Test
    public void appliesCommandsInOrder() {
        // F: (1,2) facing N, R: facing E, F: (2,2)
        assertEquals(at(2, 2, E), run(at(1, 1, N), "FRF"));
    }

    @Test
    public void robotStaysOnTheGridWhenItStopsAtTheEdge() {
        assertEquals(at(1, 2, N), run(at(1, 1, N), "F"));
    }

    @Test
    public void robotIsLostWhenItWalksOffTheNorthEdge() {
        // (1,2) is the edge, the second F falls off
        assertEquals(lostAt(1, 2, N), run(at(1, 1, N), "FF"));
    }

    @Test
    public void turningAroundAndWalkingBackStaysOnTheGrid() {
        assertEquals(at(1, 0, S), run(at(1, 1, N), "RRF"));
    }

    @Test
    public void laterRobotIgnoresTheOffWorldMoveWhereAnEarlierRobotWasLost() {
        run(at(1, 1, N), "FF");                       // robot 1 is lost at (1,2), leaving a scent

        RobotState second = run(at(1, 1, N), "FF");   // robot 2 repeats the same moves

        assertEquals(at(1, 2, N), second);            // the fall is ignored, so it is not lost
    }

    @Test
    public void robotKeepsGoingAfterIgnoringAnOffWorldMove() {
        run(at(1, 1, N), "FF");                       // robot 1 is lost at (1,2), leaving a scent

        // F: (1,2), F: ignored, R: facing E, F: (2,2)
        assertEquals(at(2, 2, E), run(at(1, 1, N), "FFRF"));
    }

    @Test
    public void stopsExecutingOnceTheRobotIsLost() {
        boolean[] secondCommandRan = {false};
        Command loseRobot = (state, world) -> state.markLost();
        Command neverRun = (state, world) -> {
            secondCommandRan[0] = true;
            return state;
        };
        RobotRunner custom =
                new RobotRunner(new CommandRegistry(Map.of('A', loseRobot, 'B', neverRun)));

        RobotState result = custom.run(at(1, 1, N), "AB", world);

        assertTrue(result.lost());
        assertFalse(secondCommandRan[0]);
    }

    @Test
    public void rejectsUnknownCommandAndReportsItsIndex() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> run(at(1, 1, N), "FFX"));

        assertEquals("Unknown command: 'X' at index 2", thrown.getMessage());
    }

    @Test
    public void unknownCommandIsRejectedBeforeAnyCommandRuns() {
        // the F would lose the robot and leave a scent, if it ran
        assertThrows(IllegalArgumentException.class, () -> run(at(1, 2, N), "FX"));

        assertFalse(world.hasScent(new Position(1, 2)));
    }

    private static RobotState at(int x, int y, Orientation orientation) {
        return new RobotState(new Position(x, y), orientation);
    }

    private static RobotState lostAt(int x, int y, Orientation orientation) {
        return at(x, y, orientation).markLost();
    }

    private RobotState run(RobotState start, String instructions) {
        return runner.run(start, instructions, world);
    }
}
