package prowl;

import java.util.Locale;
import java.util.Optional;

/**
 * A line of the simulator's output, the contract between {@link Simulator}, which prints it, and
 * {@link Viewer}, which reads it. Each round prints a {@link CreatureLine} for every creature alive
 * at its end, such as {@code mouse 62 58} or {@code chasing-cat 43 27}, and then a {@link
 * RoundEndLine}, such as {@code round 1}.
 */
sealed interface OutputLine {

  /** Returns the line as the simulator prints it, without a line terminator. */
  String formatAsText();

  /**
   * Returns the line {@code lineText} holds. Only text the simulator would print is accepted, so a
   * line formats back to exactly the text it was read from.
   *
   * @throws IllegalArgumentException when {@code lineText} is not a line the simulator prints
   */
  static OutputLine parseText(String lineText) {
    OutputLine parsedLine = readWords(lineText.split(" ", -1), lineText);
    if (!parsedLine.formatAsText().equals(lineText)) {
      throw new IllegalArgumentException(describeAsNotPrinted(lineText));
    }
    return parsedLine;
  }

  /** Returns the word the simulator prints for {@code creatureKind}. */
  static String formatKindWord(CreatureKind creatureKind) {
    return creatureKind.name().toLowerCase(Locale.ROOT).replace('_', '-');
  }

  private static OutputLine readWords(String[] lineWords, String lineText) {
    if (lineWords.length == 2 && lineWords[0].equals(RoundEndLine.KEYWORD)) {
      return new RoundEndLine(parseWholeNumber(lineWords[1], lineText));
    }
    Optional<CreatureKind> creatureKind = findKindByWord(lineWords[0]);
    if (lineWords.length == 3 && creatureKind.isPresent()) {
      int parsedColumn = parseWholeNumber(lineWords[1], lineText);
      int parsedRow = parseWholeNumber(lineWords[2], lineText);
      return new CreatureLine(creatureKind.get(), new GridPoint(parsedColumn, parsedRow));
    }
    throw new IllegalArgumentException(describeAsNotPrinted(lineText));
  }

  private static Optional<CreatureKind> findKindByWord(String kindWord) {
    for (CreatureKind candidateKind : CreatureKind.values()) {
      if (formatKindWord(candidateKind).equals(kindWord)) {
        return Optional.of(candidateKind);
      }
    }
    return Optional.empty();
  }

  private static int parseWholeNumber(String numberText, String lineText) {
    try {
      return Integer.parseInt(numberText);
    } catch (NumberFormatException notANumber) {
      throw new IllegalArgumentException(
          "\"" + numberText + "\" in \"" + lineText + "\" is not a whole number", notANumber);
    }
  }

  private static String describeAsNotPrinted(String lineText) {
    return "\"" + lineText + "\" is not a line the simulator prints";
  }

  /** A creature alive at the end of a round, and its cell. */
  record CreatureLine(CreatureKind kind, GridPoint position) implements OutputLine {

    @Override
    public String formatAsText() {
      return formatKindWord(kind) + " " + position.column() + " " + position.row();
    }
  }

  /**
   * The end of a round.
   *
   * @param roundNumber counted from 1
   * @throws IllegalArgumentException when {@code roundNumber} is below 1
   */
  record RoundEndLine(int roundNumber) implements OutputLine {

    private static final String KEYWORD = "round";

    public RoundEndLine {
      if (roundNumber < 1) {
        throw new IllegalArgumentException("round " + roundNumber + " is before the first");
      }
    }

    @Override
    public String formatAsText() {
      return KEYWORD + " " + roundNumber;
    }
  }
}
