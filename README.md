# Martian Robots

Java / Maven implementation of the Martian Robots tech test: robots move around a bounded grid
on Mars following `L`, `R` and `F` instructions. A robot that moves off the edge is lost and
leaves a scent that stops later robots falling off the same point.

## Requirements

- JDK 27 (`JAVA_HOME` must point at it)
- Maven 3.9+

## Build and test

```sh
mvn clean verify
```

## Run

Input is read from standard input, and one result line is printed per robot. 
If typing in instructions/input from command line, you have to indicate EOF by using Cmd+D or similar based on your Operating System.
Or you can give the input in a file as given below:

```sh
mvn -q compile exec:java < sample-input.txt
```

Expected output for the sample in `sample-input.txt`:

```
1 1 E
3 3 N LOST
2 3 S
```

## Input format

```
5 3            upper-right corner of the world (lower-left is 0 0)
1 1 E          robot start: x y orientation (N, E, S or W)
RFRFRFRF       instructions for that robot
```

Each robot takes two lines (position, then instructions) and finishes before the next starts.
The spec limits are enforced when parsing: coordinates up to 50 and instructions shorter than
100 characters.

## Stack

- Java 27
- Tests: JUnit 5

## Design


| Package | Class | Role |
|---|---|---|
| `com.example.domain` | `Position` | Immutable `(x, y)` grid coordinate |
| | `Orientation` | N/E/S/W with left/right turns and the step one move forward |
| | `RobotState` | Immutable position, orientation and lost flag. Transitions return a new state |
| | `World` | Grid bounds and the set of scents |
| `com.example.command` | `Command` | `RobotState execute(RobotState, World)` |
| | `TurnLeft`, `TurnRight`, `Forward` | The three commands |
| | `CommandRegistry` | Maps an instruction character to its `Command` |
| | `RobotRunner` | Resolves an instruction string and applies it, stopping when the robot is lost |
| `com.example.io` | `InputParser`, `InputMission` | Turns input lines into a `World` and a list of robots |
| | `RobotStateFormatter` | Formats a final state as `x y O` or `x y O LOST` |
| `com.example` | `App`, `Main` | Wiring and I/O |

### Adding a command

Implement `Command` and register its character in `CommandRegistry`. The parser and runner
don't need to change.

## Assumptions
- **Scent is per grid point.** The spec says an off-world move "from a grid point from which a
  robot has been previously lost" is ignored, so a scent blocks every off-world move from that
  point (a corner scent blocks both directions). Moves that stay inside the world are never
  affected by a scent.
- **`Forward` leaves the scent.** It writes the scent at the last position just before the robot
  becomes lost.
- **A lost robot is final.** Its last position and orientation are kept for the output. Any
  further instruction is ignored and leaves its state unchanged, without throwing: `RobotState`
  transitions on a lost robot return the same state, and `Forward` leaves no scent for a lost
  robot. The runner also stops at the first lost state.

## Decisions
- **Design**
  - Since the requirements are compact, dependencies are wired by hand (constructor injection in `Main`). There is no DI framework.
  - Created an output formatter `RobotStateFormatter` rather than overriding a toString() method for RobotState, as the output format is part of the contract and should be independent
- **Instructions are validated before anything runs.** An unknown character is rejected as
  `Unknown command: 'X' at index N`, so a bad instruction string cannot leave scents behind.
- **Character commands.** Each command is one character, as in the brief.
- **Error handling.** 
  - Bad input throws `IllegalArgumentException` with a clear message, which
    `Main` reports on standard error.
  - Invalid input prints `Error: <message>` to standard error (with the line number where
    relevant) and exits with status 1. No results are printed in that case.
  - Exits at the point of error, without continuing to process or navigate rest of the robots.
  - Runtime exceptions, which are unexpected, will not print any output.
- **Parsing.**
  - Extra whitespace around values is accepted.
  - Trailing blank lines are ignored. Any other blank line is an instruction line, so a robot
    can have no instructions.
  - A final robot whose empty instruction line is the last line is therefore treated as missing
    its instructions and rejected.
  - Instruction characters are checked by the runner, not the parser. This makes the runner not get tied to the commands. but a slight disadvantage is that the error messages will not have the line 
    number, if it failed at runner.
- **Data Store**
  - In memory to keep it simple, disadvantage is that scents are lost on application restart.

## Next steps / Improvements

- Take an input file path as an argument, and package a runnable jar.
- Report every input error at once instead of stopping at the first.
- Improve run time exception handling, so we still have an output with clear distinction between robots that failed and robots that were able to navigate
- Use a database for durable persistence that survives app restarts
- Add an end-to-end test that drives `Main` through standard input and output.
- Dependency Injection is a core pattern, which can be introduced to make switching implementation, testing etc easier.
