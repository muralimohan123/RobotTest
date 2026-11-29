package com.example.command;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CommandRegistryTest {

    @Test
    public void standardRegistryMapsLToTurnLeft() {
        assertTrue(CommandRegistry.standard().get('L') instanceof TurnLeft);
    }

    @Test
    public void standardRegistryMapsRToTurnRight() {
        assertTrue(CommandRegistry.standard().get('R') instanceof TurnRight);
    }

    @Test
    public void standardRegistryMapsFToForward() {
        assertTrue(CommandRegistry.standard().get('F') instanceof Forward);
    }

    @Test
    public void rejectsUnknownCommand() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> CommandRegistry.standard().get('X'));

        assertEquals("Unknown command: 'X'", thrown.getMessage());
    }

    @Test
    public void commandSymbolsAreCaseSensitive() {
        assertThrows(IllegalArgumentException.class, () -> CommandRegistry.standard().get('f'));
    }

    @Test
    public void laterChangesToTheSourceMapDoNotAffectTheRegistry() {
        Map<Character, Command> source = new HashMap<>();
        source.put('L', new TurnLeft());
        CommandRegistry registry = new CommandRegistry(source);

        source.put('X', (state, world) -> state);

        assertThrows(IllegalArgumentException.class, () -> registry.get('X'));
    }
}
