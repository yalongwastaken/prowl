package prowl;

import java.util.List;
import java.util.Random;

/**
 * Plays the simulation and prints every round to standard output as {@link OutputLine}s. A run is
 * decided by its seed, which defaults to {@link #DEFAULT_SEED}, so the same arguments always print
 * the same run. It stops quietly when whatever reads its output closes it, as {@code head} does,
 * like other Unix tools. {@code --help} prints {@link #HELP_TEXT} to standard output. An argument
 * that is missing, extra, or not a whole number in its range prints the problem, naming the range,
 * and the usage to standard error and exits with {@link #USAGE_ERROR_STATUS}.
 */
public final class Simulator {

  private static final long DEFAULT_SEED = 100;
  private static final int USAGE_ERROR_STATUS = 2;
  private static final String HELP_OPTION = "--help";
  private static final String USAGE_LINE =
      "Usage: java -cp target/classes prowl.Simulator MICE CATS ROUNDS [SEED]";
  private static final String HELP_TEXT =
      USAGE_LINE
          + "\n"
          + """
          Play a predator/prey simulation and print every round as text.

            MICE    how many mice the city starts with
            CATS    how many cats the city starts with
            ROUNDS  how many rounds to play
            SEED    the whole number that decides the run (default: %d)

          Each round prints one line per creature alive at its end, such as
          "%s" or "%s", and then "%s".

          Exit status: 0 on success, %d when an argument is missing or invalid.

          Example: java -cp target/classes prowl.Simulator 10 3 500 42
          """
              .formatted(
                  DEFAULT_SEED,
                  new OutputLine.CreatureLine(CreatureKind.MOUSE, new GridPoint(62, 58))
                      .formatAsText(),
                  new OutputLine.CreatureLine(CreatureKind.CHASING_CAT, new GridPoint(43, 27))
                      .formatAsText(),
                  new OutputLine.RoundEndLine(1).formatAsText(),
                  USAGE_ERROR_STATUS);

  private Simulator() {}

  public static void main(String[] arguments) {
    if (List.of(arguments).contains(HELP_OPTION)) {
      System.out.print(HELP_TEXT);
      return;
    }
    RunSettings runSettings;
    try {
      runSettings = RunSettings.parseArguments(arguments);
    } catch (IllegalArgumentException argumentProblem) {
      System.err.println("error: " + argumentProblem.getMessage());
      System.err.println(USAGE_LINE);
      System.err.println("Run with " + HELP_OPTION + " for more information.");
      System.exit(USAGE_ERROR_STATUS);
      return;
    }
    printRun(runSettings);
  }

  private static void printRun(RunSettings runSettings) {
    City simulatedCity =
        new City(
            runSettings.startingMice(), runSettings.startingCats(), new Random(runSettings.seed()));
    for (int playedRounds = 0; playedRounds < runSettings.roundsToPlay(); playedRounds++) {
      int roundNumber = playedRounds + 1;
      for (Creature survivingCreature : simulatedCity.playRound()) {
        OutputLine creatureLine =
            new OutputLine.CreatureLine(
                survivingCreature.getDisplayKind(), survivingCreature.getPosition());
        System.out.println(creatureLine.formatAsText());
      }
      System.out.println(new OutputLine.RoundEndLine(roundNumber).formatAsText());
      // checkError flushes the round and turns true once the reader has closed the pipe
      if (System.out.checkError()) {
        return;
      }
    }
  }

  /** What one run plays: the starting counts, how many rounds, and the seed that decides it. */
  private record RunSettings(int startingMice, int startingCats, int roundsToPlay, long seed) {

    /**
     * Returns the settings {@code arguments} give.
     *
     * @throws IllegalArgumentException naming the argument that is missing, extra, or invalid
     */
    static RunSettings parseArguments(String[] arguments) {
      if (arguments.length < 3 || arguments.length > 4) {
        throw new IllegalArgumentException("expected 3 or 4 arguments, got " + arguments.length);
      }
      int startingMice = parseCount(arguments[0], "MICE");
      int startingCats = parseCount(arguments[1], "CATS");
      int roundsToPlay = parseCount(arguments[2], "ROUNDS");
      long chosenSeed = arguments.length == 4 ? parseSeed(arguments[3]) : DEFAULT_SEED;
      return new RunSettings(startingMice, startingCats, roundsToPlay, chosenSeed);
    }

    private static int parseCount(String countText, String countName) {
      String rangeErrorPrefix =
          countName + " must be a whole number from 0 to " + Integer.MAX_VALUE + ", not ";
      int parsedCount;
      try {
        parsedCount = Integer.parseInt(countText);
      } catch (NumberFormatException notACount) {
        throw new IllegalArgumentException(rangeErrorPrefix + "\"" + countText + "\"", notACount);
      }
      if (parsedCount < 0) {
        throw new IllegalArgumentException(rangeErrorPrefix + parsedCount);
      }
      return parsedCount;
    }

    private static long parseSeed(String seedText) {
      try {
        return Long.parseLong(seedText);
      } catch (NumberFormatException notANumber) {
        throw new IllegalArgumentException(
            String.format(
                "SEED must be a whole number from %d to %d, not \"%s\"",
                Long.MIN_VALUE, Long.MAX_VALUE, seedText),
            notANumber);
      }
    }
  }
}
