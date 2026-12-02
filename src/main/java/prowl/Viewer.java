package prowl;

import java.awt.AWTError;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.HeadlessException;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.reflect.InvocationTargetException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;

/**
 * Draws the simulation in a window as it reads {@link Simulator}'s output from standard input, one
 * round every {@link #MILLISECONDS_PER_ROUND} milliseconds, each creature a square cell in the
 * color {@link #chooseCreatureColor} gives its kind. The window opens with the first round and
 * keeps the last one on screen once the input ends; closing it exits. {@code --help} prints the
 * usage to standard output. Any other argument, or a line the simulator does not print, is named on
 * standard error and exits with {@link #USAGE_ERROR_STATUS}; a round arriving where there is no
 * display to draw on exits with {@link #NO_DISPLAY_STATUS}.
 */
public final class Viewer {

  private static final int CELL_SIZE_PIXELS = 10;
  private static final long MILLISECONDS_PER_ROUND = 50;
  private static final int USAGE_ERROR_STATUS = 2;
  private static final int NO_DISPLAY_STATUS = 3;
  private static final String HELP_OPTION = "--help";
  private static final String USAGE_LINE = "Usage: java -cp target/classes prowl.Viewer";

  private Viewer() {}

  public static void main(String[] arguments)
      throws IOException, InterruptedException, InvocationTargetException {
    if (arguments.length > 0) {
      answerArguments(arguments);
      return;
    }
    RoundWindow roundWindow = new RoundWindow();
    BufferedReader simulationInput =
        new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
    List<OutputLine.CreatureLine> roundCreatures = new ArrayList<>();
    int lineNumber = 0;
    for (String lineText = simulationInput.readLine();
        lineText != null;
        lineText = simulationInput.readLine()) {
      lineNumber++;
      OutputLine parsedLine;
      try {
        parsedLine = OutputLine.parseText(lineText);
      } catch (IllegalArgumentException notSimulatorOutput) {
        exitWithUsageError(
            "line " + lineNumber + " of the input: " + notSimulatorOutput.getMessage());
        return;
      }
      if (parsedLine instanceof OutputLine.CreatureLine creatureLine) {
        roundCreatures.add(creatureLine);
      } else if (parsedLine instanceof OutputLine.RoundEndLine roundEndLine) {
        roundWindow.showRound(roundEndLine.roundNumber(), roundCreatures);
        roundCreatures = new ArrayList<>();
        Thread.sleep(MILLISECONDS_PER_ROUND);
      }
    }
  }

  /** Prints the help for {@code --help}, and refuses any other argument. */
  private static void answerArguments(String[] arguments) {
    if (List.of(arguments).contains(HELP_OPTION)) {
      System.out.print(formatHelpText());
      return;
    }
    exitWithUsageError("unexpected argument \"" + arguments[0] + "\"");
  }

  private static String formatHelpText() {
    StringJoiner colorLegend = new StringJoiner(", ");
    for (CreatureKind creatureKind : CreatureKind.values()) {
      colorLegend.add(
          OutputLine.formatKindWord(creatureKind) + " " + chooseCreatureColor(creatureKind).name());
    }
    return USAGE_LINE
        + "\n"
        + """
        Draw a run of prowl.Simulator in a window as it reads it from standard input,
        one round every %d ms. Colors: %s.
        The window opens with the first round and keeps the last one on screen
        until it is closed.

        Exit status: 0 on success, %d for an argument other than --help or for a
        line prowl.Simulator does not print, %d when there is no display to draw on.

        Example: java -cp target/classes prowl.Simulator 10 3 500 | java -cp target/classes prowl.Viewer
        """
            .formatted(MILLISECONDS_PER_ROUND, colorLegend, USAGE_ERROR_STATUS, NO_DISPLAY_STATUS);
  }

  private static void exitWithNoDisplay(String problemDescription) {
    System.err.println(
        "error: " + problemDescription + "; run the viewer where a screen is available");
    System.exit(NO_DISPLAY_STATUS);
  }

  private static void exitWithUsageError(String problemDescription) {
    System.err.println("error: " + problemDescription);
    System.err.println(USAGE_LINE);
    System.err.println("Run with " + HELP_OPTION + " for more information.");
    System.exit(USAGE_ERROR_STATUS);
  }

  /** Paints {@code roundCreatures} onto {@code canvas}, replacing whatever it showed. */
  private static void paintRound(
      BufferedImage canvas, List<OutputLine.CreatureLine> roundCreatures) {
    Graphics2D canvasPainter = canvas.createGraphics();
    canvasPainter.setColor(Color.WHITE);
    canvasPainter.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
    for (OutputLine.CreatureLine creatureLine : roundCreatures) {
      int cellLeftPixel = creatureLine.position().column() * CELL_SIZE_PIXELS;
      int cellTopPixel = creatureLine.position().row() * CELL_SIZE_PIXELS;
      canvasPainter.setColor(chooseCreatureColor(creatureLine.kind()).paint());
      canvasPainter.fillRect(cellLeftPixel, cellTopPixel, CELL_SIZE_PIXELS, CELL_SIZE_PIXELS);
      canvasPainter.setColor(Color.BLACK);
      canvasPainter.drawRect(
          cellLeftPixel, cellTopPixel, CELL_SIZE_PIXELS - 1, CELL_SIZE_PIXELS - 1);
    }
    canvasPainter.dispose();
  }

  private static CreatureColor chooseCreatureColor(CreatureKind creatureKind) {
    return switch (creatureKind) {
      case MOUSE -> new CreatureColor(Color.BLUE, "blue");
      case CAT -> new CreatureColor(Color.YELLOW, "yellow");
      case CHASING_CAT -> new CreatureColor(Color.CYAN, "cyan");
    };
  }

  /** The color a kind of creature is painted in, and the word the help calls it. */
  private record CreatureColor(Color paint, String name) {}

  /**
   * The window, opened when the first round arrives so that input the simulator did not print fails
   * before any window appears. Built and changed on Swing's event thread, as Swing requires.
   */
  private static final class RoundWindow {

    private final BufferedImage canvas =
        new BufferedImage(
            City.WIDTH * CELL_SIZE_PIXELS,
            City.HEIGHT * CELL_SIZE_PIXELS,
            BufferedImage.TYPE_INT_RGB);
    private JLabel canvasLabel;
    private JFrame window;

    /**
     * Shows {@code roundCreatures} as round {@code roundNumber}, opening the window for the first.
     * Exits with {@link #NO_DISPLAY_STATUS} when the window cannot open: Swing refuses one when
     * there is no display at all, and AWT fails to start when the display named cannot be reached.
     */
    void showRound(int roundNumber, List<OutputLine.CreatureLine> roundCreatures)
        throws InterruptedException, InvocationTargetException {
      try {
        SwingUtilities.invokeAndWait(() -> paintAndShowRound(roundNumber, roundCreatures));
      } catch (AWTError unreachableDisplay) {
        exitWithNoDisplay(
            "the display cannot be reached (" + unreachableDisplay.getMessage() + ")");
      } catch (InvocationTargetException failureOnEventThread) {
        if (!(failureOnEventThread.getCause() instanceof HeadlessException)) {
          throw failureOnEventThread;
        }
        exitWithNoDisplay("there is no display to draw on");
      }
    }

    private void paintAndShowRound(int roundNumber, List<OutputLine.CreatureLine> roundCreatures) {
      paintRound(canvas, roundCreatures);
      if (window == null) {
        openWindow();
      }
      window.setTitle("prowl, round " + roundNumber);
      canvasLabel.repaint();
    }

    private void openWindow() {
      canvasLabel = new JLabel(new ImageIcon(canvas));
      window = new JFrame();
      window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
      window.add(canvasLabel);
      window.setResizable(false);
      window.pack();
      window.setVisible(true);
    }
  }
}
