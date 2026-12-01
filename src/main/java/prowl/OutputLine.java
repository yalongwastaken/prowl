package prowl;

import java.util.Locale;

/**
 * A line of the simulator's output. Each round prints a {@link CreatureLine} for every creature
 * alive at its end, such as {@code mouse 62 58} or {@code chasing-cat 43 27}, and then a {@link
 * RoundEndLine}, such as {@code round 1}.
 */
sealed interface OutputLine {

  /** Returns the line as the simulator prints it, without a line terminator. */
  String formatAsText();

  /** A creature alive at the end of a round, and its cell. */
  record CreatureLine(CreatureKind kind, GridPoint position) implements OutputLine {

    @Override
    public String formatAsText() {
      return formatKind(kind) + " " + position.column() + " " + position.row();
    }

    /** Returns the word for {@code creatureKind}: its name in lower case, joined by hyphens. */
    private static String formatKind(CreatureKind creatureKind) {
      return creatureKind.name().toLowerCase(Locale.ROOT).replace('_', '-');
    }
  }

  /** The end of a round, numbered from 1. */
  record RoundEndLine(int roundNumber) implements OutputLine {

    private static final String KEYWORD = "round";

    @Override
    public String formatAsText() {
      return KEYWORD + " " + roundNumber;
    }
  }
}
