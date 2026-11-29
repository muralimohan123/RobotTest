package com.example;

import com.example.command.CommandRegistry;
import com.example.command.RobotRunner;
import com.example.io.InputParser;
import com.example.io.RobotStateFormatter;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws IOException {
        App app = new App(
                new InputParser(),
                new RobotRunner(CommandRegistry.standard()),
                new RobotStateFormatter());

        BufferedReader stdin = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        List<String> lines = stdin.lines().toList();

        try {
            app.run(lines).forEach(System.out::println);
        } catch (IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }
}
