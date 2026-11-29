package com.example;

import com.example.command.CommandRegistry;
import com.example.command.RobotRunner;
import com.example.io.InputParser;
import com.example.io.RobotStateFormatter;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AppTest {

    private final App app = new App(
            new InputParser(),
            new RobotRunner(CommandRegistry.standard()),
            new RobotStateFormatter());

    @Test
    public void producesTheExpectedOutputForTheSampleInput() {
        List<String> output = app.run(List.of(
                "5 3",
                "1 1 E",
                "RFRFRFRF",
                "3 2 N",
                "FRRFLLFFRRFLL",
                "0 3 W",
                "LLFFFLFLFL"));

        assertEquals(List.of(
                "1 1 E",
                "3 3 N LOST",
                "2 3 S"), output);
    }

    @Test
    public void outputsNothingWhenThereAreNoRobots() {
        assertTrue(app.run(List.of("5 3")).isEmpty());
    }

    @Test
    public void scentLeftByALostRobotProtectsLaterRobotsInTheSameRun() {
        List<String> output = app.run(List.of(
                "5 3",
                "3 3 N",
                "F",
                "3 3 N",
                "F"));

        assertEquals(List.of("3 3 N LOST", "3 3 N"), output);
    }

    @Test
    public void scentsAreNotRememberedBetweenRuns() {
        List<String> input = List.of("5 3", "3 3 N", "F");

        assertEquals(List.of("3 3 N LOST"), app.run(input));
        assertEquals(List.of("3 3 N LOST"), app.run(input));
    }

    @Test
    public void rejectsMalformedInputWithTheOffendingLine() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> app.run(List.of("5 3", "1 1 X", "F")));

        assertEquals("Line 2: Unknown orientation: 'X'", thrown.getMessage());
    }

    @Test
    public void rejectsAnUnknownInstructionWithItsIndex() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> app.run(List.of("5 3", "1 1 E", "FX")));

        assertEquals("Unknown command: 'X' at index 1", thrown.getMessage());
    }
}
