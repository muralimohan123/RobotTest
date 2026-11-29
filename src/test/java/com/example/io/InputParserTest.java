package com.example.io;

import com.example.domain.Orientation;
import com.example.domain.Position;
import com.example.domain.RobotState;
import com.example.domain.World;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.example.domain.Orientation.E;
import static com.example.domain.Orientation.N;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class InputParserTest {

    private final InputParser parser = new InputParser();

    @Test
    public void parsesTheWorldSize() {
        World world = parser.parse(List.of("5 3")).world();

        assertTrue(world.contains(new Position(5, 3)));
        assertFalse(world.contains(new Position(6, 3)));
        assertFalse(world.contains(new Position(5, 4)));
    }

    @Test
    public void worldWithNoRobotsHasNoRobots() {
        assertTrue(parser.parse(List.of("5 3")).robots().isEmpty());
    }

    @Test
    public void parsesARobotsStartAndInstructions() {
        InputMission mission = parser.parse(List.of("5 3", "1 1 E", "RFRF"));

        assertEquals(List.of(new InputMission.Robot(at(1, 1, E), "RFRF")), mission.robots());
    }

    @Test
    public void parsesSeveralRobotsInOrder() {
        InputMission mission = parser.parse(List.of("5 3", "1 1 E", "RF", "3 2 N", "FL"));

        assertEquals(List.of(
                new InputMission.Robot(at(1, 1, E), "RF"),
                new InputMission.Robot(at(3, 2, N), "FL")), mission.robots());
    }

    @Test
    public void toleratesExtraWhitespace() {
        InputMission mission = parser.parse(List.of("  5   3 ", " 1   1  E ", " RF "));

        assertEquals(List.of(new InputMission.Robot(at(1, 1, E), "RF")), mission.robots());
        assertTrue(mission.world().contains(new Position(5, 3)));
    }

    @Test
    public void ignoresTrailingBlankLines() {
        InputMission mission = parser.parse(List.of("5 3", "1 1 E", "RF", "", "  "));

        assertEquals(1, mission.robots().size());
    }

    @Test
    public void acceptsARobotWithNoInstructions() {
        InputMission mission = parser.parse(List.of("5 3", "1 1 E", "", "0 0 N", "F"));

        assertEquals(List.of(
                new InputMission.Robot(at(1, 1, E), ""),
                new InputMission.Robot(at(0, 0, N), "F")), mission.robots());
    }

    @Test
    public void startPositionOnTheEdgeIsInsideTheWorld() {
        InputMission mission = parser.parse(List.of("5 3", "5 3 N", "F"));

        assertEquals(at(5, 3, N), mission.robots().get(0).start());
    }

    @Test
    public void rejectsEmptyInput() {
        assertRejected("Input is empty: expected the world size on the first line");
        assertRejected("Input is empty: expected the world size on the first line", "", " ");
    }

    @Test
    public void rejectsAWorldLineWithTheWrongNumberOfValues() {
        assertRejected("Line 1: expected the world size as 'maxX maxY' but was '5'", "5");
        assertRejected("Line 1: expected the world size as 'maxX maxY' but was '5 3 1'", "5 3 1");
    }

    @Test
    public void rejectsANonNumericWorldSize() {
        assertRejected("Line 1: expected a whole number but was 'x'", "5 x");
    }

    @Test
    public void rejectsANegativeWorldSize() {
        assertRejected("Line 1: World bounds must not be negative: -1 3", "-1 3");
    }

    @Test
    public void acceptsAWorldAtTheMaximumSize() {
        World world = parser.parse(List.of("50 50")).world();

        assertTrue(world.contains(new Position(50, 50)));
    }

    @Test
    public void rejectsAWorldLargerThanTheMaximumSize() {
        assertRejected("Line 1: world size must not exceed 50 but was '51 3'", "51 3");
        assertRejected("Line 1: world size must not exceed 50 but was '5 51'", "5 51");
    }

    @Test
    public void rejectsAPositionLineWithTheWrongNumberOfValues() {
        assertRejected("Line 2: expected the robot position as 'x y O' but was '1 1'",
                "5 3", "1 1", "F");
    }

    @Test
    public void rejectsAMultiCharacterOrientation() {
        assertRejected("Line 2: expected the robot position as 'x y O' but was '1 1 EE'",
                "5 3", "1 1 EE", "F");
    }

    @Test
    public void rejectsANonNumericCoordinate() {
        assertRejected("Line 2: expected a whole number but was 'a'", "5 3", "a 1 E", "F");
    }

    @Test
    public void rejectsAnUnknownOrientation() {
        assertRejected("Line 2: Unknown orientation: 'X'", "5 3", "1 1 X", "F");
    }

    @Test
    public void rejectsAStartPositionOutsideTheWorld() {
        assertRejected("Line 2: start position 6 1 is outside the world", "5 3", "6 1 E", "F");
        assertRejected("Line 2: start position -1 1 is outside the world", "5 3", "-1 1 E", "F");
    }

    @Test
    public void acceptsInstructionsJustUnderTheLengthLimit() {
        String instructions = "F".repeat(99);

        InputMission mission = parser.parse(List.of("5 3", "1 1 E", instructions));

        assertEquals(instructions, mission.robots().get(0).instructions());
    }

    @Test
    public void rejectsInstructionsAtTheLengthLimit() {
        assertRejected("Line 3: instructions must be shorter than 100 characters but were 100",
                "5 3", "1 1 E", "F".repeat(100));
    }

    @Test
    public void rejectsARobotWithoutAnInstructionLine() {
        assertRejected("Line 4: missing instructions for the robot",
                "5 3", "1 1 E", "RF", "3 2 N");
    }

    @Test
    public void reportsTheLineNumberOfTheSecondRobot() {
        assertRejected("Line 4: Unknown orientation: 'X'",
                "5 3", "1 1 E", "RF", "3 2 X", "F");
    }

    private static RobotState at(int x, int y, Orientation orientation) {
        return new RobotState(new Position(x, y), orientation);
    }

    private void assertRejected(String expectedMessage, String... lines) {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> parser.parse(List.of(lines)));

        assertEquals(expectedMessage, thrown.getMessage());
    }
}
