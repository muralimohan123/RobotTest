package com.example.command;

import com.example.domain.Orientation;
import com.example.domain.Position;
import com.example.domain.RobotState;
import com.example.domain.World;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ForwardTest {

    private final Command forward = new Forward();
    private World world;

    @BeforeEach
    public void setUp() {
        world = new World(5, 3);
    }

    @Test
    public void movesOneStepInTheFacingDirection() {
        assertEquals(new Position(2, 3), execute(2, 2, Orientation.N).position());
        assertEquals(new Position(3, 2), execute(2, 2, Orientation.E).position());
        assertEquals(new Position(2, 1), execute(2, 2, Orientation.S).position());
        assertEquals(new Position(1, 2), execute(2, 2, Orientation.W).position());
    }

    @Test
    public void keepsOrientationAndIsNotLostWhenMovingInsideTheWorld() {
        RobotState result = execute(2, 2, Orientation.E);

        assertEquals(Orientation.E, result.orientation());
        assertFalse(result.lost());
    }

    @Test
    public void canMoveOntoTheEdgeOfTheWorld() {
        RobotState result = execute(4, 3, Orientation.E);

        assertEquals(new Position(5, 3), result.position());
        assertFalse(result.lost());
    }

    @Test
    public void doesNotLeaveAScentWhenMovingInsideTheWorld() {
        execute(2, 2, Orientation.N);

        assertFalse(world.hasScent(new Position(2, 2)));
        assertFalse(world.hasScent(new Position(2, 3)));
    }

    @Test
    public void isLostWhenMovingOffAnyEdge() {
        assertTrue(execute(2, 3, Orientation.N).lost());
        assertTrue(execute(5, 2, Orientation.E).lost());
        assertTrue(execute(2, 0, Orientation.S).lost());
        assertTrue(execute(0, 2, Orientation.W).lost());
    }

    @Test
    public void lostRobotKeepsItsLastPositionAndOrientation() {
        RobotState result = execute(3, 3, Orientation.N);

        assertEquals(new Position(3, 3), result.position());
        assertEquals(Orientation.N, result.orientation());
    }

    @Test
    public void leavesAScentAtTheLastPositionWhenLost() {
        execute(3, 3, Orientation.N);

        assertTrue(world.hasScent(new Position(3, 3)));
        assertFalse(world.hasScent(new Position(3, 4)));
    }

    @Test
    public void ignoresMovingOffTheWorldFromAScentedPoint() {
        world.leaveScent(new Position(3, 3));

        RobotState result = execute(3, 3, Orientation.N);

        assertEquals(new RobotState(new Position(3, 3), Orientation.N), result);
        assertFalse(result.lost());
    }

    @Test
    public void scentDoesNotStopMovesThatStayInsideTheWorld() {
        world.leaveScent(new Position(3, 3));

        RobotState result = execute(3, 3, Orientation.W);

        assertEquals(new Position(2, 3), result.position());
        assertFalse(result.lost());
    }

    @Test
    public void canMoveOntoAScentedPoint() {
        world.leaveScent(new Position(3, 3));

        RobotState result = execute(3, 2, Orientation.N);

        assertEquals(new Position(3, 3), result.position());
        assertFalse(result.lost());
    }

    @Test
    public void scentAtACornerBlocksBothOffWorldDirections() {
        world.leaveScent(new Position(5, 3));

        assertFalse(execute(5, 3, Orientation.N).lost());
        assertFalse(execute(5, 3, Orientation.E).lost());
    }

    @Test
    public void secondRobotIsProtectedByTheScentOfTheFirst() {
        assertTrue(execute(3, 3, Orientation.N).lost());

        RobotState second = execute(3, 3, Orientation.N);

        assertFalse(second.lost());
        assertEquals(new Position(3, 3), second.position());
    }

    @Test
    public void lostRobotStaysWhereItIsInsteadOfMoving() {
        RobotState lost = new RobotState(new Position(2, 2), Orientation.N).markLost();

        assertEquals(lost, forward.execute(lost, world));
    }

    @Test
    public void lostRobotAtAnEdgeLeavesNoNewScent() {
        RobotState lost = new RobotState(new Position(3, 3), Orientation.N).markLost();

        assertEquals(lost, forward.execute(lost, world));
        assertFalse(world.hasScent(new Position(3, 3)));
    }

    @Test
    public void lostRobotAtAScentedEdgeStaysUnchanged() {
        world.leaveScent(new Position(3, 3));
        RobotState lost = new RobotState(new Position(3, 3), Orientation.N).markLost();

        assertEquals(lost, forward.execute(lost, world));
    }

    private RobotState execute(int x, int y, Orientation orientation) {
        return forward.execute(new RobotState(new Position(x, y), orientation), world);
    }
}
