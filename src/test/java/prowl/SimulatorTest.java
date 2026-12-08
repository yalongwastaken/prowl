package prowl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SimulatorTest {

  private static final int ROUNDS_TO_PLAY = 300;

  // playing this many rounds out takes far longer than the timeout below, even into a reader that
  // keeps up, so only a simulator that stops when its output closes exits in time
  private static final int ROUNDS_TOO_MANY_TO_PLAY_OUT = 20_000_000;
  private static final long CLOSED_OUTPUT_EXIT_SECONDS = 10;

  @TempDir Path workDirectory;

  @Test
  void everyPrintedLineReadsBackUnchangedAndEveryRoundEndsInOrder() throws Exception {
    ProgramRun simulatorRun = runSimulator("40", "8", String.valueOf(ROUNDS_TO_PLAY), "7");

    List<Integer> endedRounds = new ArrayList<>();
    for (String lineText : simulatorRun.standardOutput().lines().toList()) {
      OutputLine parsedLine = OutputLine.parseText(lineText);
      assertEquals(lineText, parsedLine.formatAsText());
      if (parsedLine instanceof OutputLine.RoundEndLine roundEndLine) {
        endedRounds.add(roundEndLine.roundNumber());
      }
    }
    List<Integer> playedRounds = new ArrayList<>();
    for (int roundNumber = 1; roundNumber <= ROUNDS_TO_PLAY; roundNumber++) {
      playedRounds.add(roundNumber);
    }
    assertEquals(playedRounds, endedRounds);
  }

  @Test
  void sameArgumentsPrintTheSameRunWithOrWithoutASeedAndAnotherSeedPrintsAnother()
      throws Exception {
    String seededRun = runSimulator("10", "3", "200", "7").standardOutput();
    String repeatedSeededRun = runSimulator("10", "3", "200", "7").standardOutput();
    String otherSeedRun = runSimulator("10", "3", "200", "8").standardOutput();
    String defaultSeedRun = runSimulator("10", "3", "200").standardOutput();
    String repeatedDefaultSeedRun = runSimulator("10", "3", "200").standardOutput();

    assertEquals(seededRun, repeatedSeededRun);
    assertNotEquals(seededRun, otherSeedRun);
    assertEquals(defaultSeedRun, repeatedDefaultSeedRun);
  }

  @Test
  void completeRunWritesOnlyToStandardOutputAndExitsZero() throws Exception {
    ProgramRun simulatorRun = runSimulator("10", "3", "50", "5");

    List<String> printedLines = simulatorRun.standardOutput().lines().toList();
    assertEquals(0, simulatorRun.exitStatus());
    assertEquals("round 50", printedLines.get(printedLines.size() - 1));
    assertEquals("", simulatorRun.standardError());
  }

  @Test
  void helpWritesOnlyToStandardOutputAndExitsZero() throws Exception {
    ProgramRun helpRun = runSimulator("--help");

    assertEquals(0, helpRun.exitStatus());
    assertTrue(helpRun.standardOutput().startsWith("Usage:"));
    assertEquals("", helpRun.standardError());
  }

  @Test
  void malformedArgumentWritesOnlyToStandardErrorAndExitsTwo() throws Exception {
    ProgramRun simulatorRun = runSimulator("10", "three", "50");

    assertEquals(2, simulatorRun.exitStatus());
    assertEquals("", simulatorRun.standardOutput());
    assertTrue(simulatorRun.standardError().contains("CATS"));
    assertTrue(simulatorRun.standardError().contains("\"three\""));
    assertTrue(simulatorRun.standardError().contains("Usage:"));
  }

  @Test
  void closedOutputEndsTheRunQuietlyInsteadOfPlayingItOut() throws Exception {
    List<String> simulatorCommand =
        ProgramRun.buildJavaCommand(
            Simulator.class, "10", "3", String.valueOf(ROUNDS_TOO_MANY_TO_PLAY_OUT));
    Path errorFile = workDirectory.resolve("error.txt");
    Process simulatorProcess =
        new ProcessBuilder(simulatorCommand).redirectError(errorFile.toFile()).start();
    try (BufferedReader simulatorOutput = simulatorProcess.inputReader()) {
      simulatorOutput.readLine();
    }

    boolean exitedInTime = simulatorProcess.waitFor(CLOSED_OUTPUT_EXIT_SECONDS, TimeUnit.SECONDS);
    simulatorProcess.destroyForcibly();
    assertTrue(exitedInTime, "the simulator kept playing after its output was closed");
    assertEquals(0, simulatorProcess.exitValue());
    assertEquals("", Files.readString(errorFile));
  }

  private ProgramRun runSimulator(String... arguments) throws Exception {
    return ProgramRun.runProgram(workDirectory, Simulator.class, "", arguments);
  }
}
